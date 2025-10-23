"""
main.py
- FastAPI 엔트리포인트
- /health     : 모델/아티팩트 로드 상태 확인
- /predict-3y : scope1/2/3의 3개년 예측(프론트 차트 바인딩용)  [service.py + schemas.py 사용]
- /predict/run: DB 기반 일괄 예측 삽입(2025~2027)             [models/esg_linear.py 사용]
- /predict    : prediction 테이블 조회 (company_id/연도 필터)
"""

from __future__ import annotations
import datetime as dt
from typing import List, Dict

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

# ---- 팀원이 만든 모듈: 변경하지 않음 -------------------------
from .schemas import Predict3YRequest, Predict3YResponse, YearValue
from .service import load_artifacts, predict_3y, model_meta, _resolve_latest_dir

# ---- DB/모델 삽입용(우리 추가 엔드포인트에서만 사용) --------
import pandas as pd
from .db_config import get_engine
from .models.esg_linear import run_predictions, FUTURE_YEARS
# -------------------------------------------------------------

app = FastAPI(title="ESG-ML FastAPI", version="1.0.0")

# CORS (개발 편의상 전체 허용; 운영 시 FE 도메인으로 제한 권장)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],        # TODO: prod에서 ["https://fe.example.com"] 등으로 제한
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

_LOADED = False
_LOAD_MSG = ""


@app.on_event("startup")
def _startup():
    """
    서버 기동 시 모델/피처 로딩 시도
    - 성공하면 실제 모델 예측 사용
    - 실패하면 service.py 내부 백업 규칙으로 동작(프론트 개발 연속성 보장)
    """
    global _LOADED, _LOAD_MSG
    ok, msg = load_artifacts()
    _LOADED, _LOAD_MSG = ok, msg
    print(f"[ML] loaded={ok} msg={msg}")


@app.get("/health")
def health():
    """배포 점검용 엔드포인트: 상태/모델 경로/메타 확인"""
    try:
        path = str(_resolve_latest_dir()) if _resolve_latest_dir() else None
    except Exception:
        path = None
    return {
        "status": "ok",
        "model_loaded": _LOADED,
        "message": _LOAD_MSG,
        "model_path": path,
        "model_meta": model_meta(),
    }


@app.post("/predict-3y", response_model=Predict3YResponse)
def predict_3y_api(req: Predict3YRequest):
    """
    3개년 예측 (service.py 모델/백업 규칙 기반)
    - 입력: company_id, (선택) start_year, features(dict)
    - 출력: scope1/2/3 각각 YearValue[3]
    """
    start_year = req.start_year or (dt.date.today().year + 1)

    try:
        result = predict_3y(req.features)  # {"scope1":[...], "scope2":[...], "scope3":[...]}
    except KeyError as e:
        raise HTTPException(status_code=400, detail=str(e))  # 필수 피처 누락 등
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Prediction error: {e}")

    years = [start_year + i for i in range(3)]
    forecasts: Dict[str, List[YearValue]] = {
        k: [YearValue(year=y, value=float(v)) for y, v in zip(years, vals)]
        for k, vals in result.items()
    }

    return Predict3YResponse(
        company_id=req.company_id,
        forecasts=forecasts,
        model=model_meta(),
    )


# ================== 추가: DB 삽입/조회 라인 ===================

@app.post("/predict/run")
def predict_run():
    """
    DB 기반 일괄 예측 삽입(2025~2027). FE에서 버튼 한 번으로 배치 트리거용.
    models/esg_linear.run_predictions()가 prediction 테이블에 insert.
    """
    try:
        n = run_predictions()
        return {"inserted": n, "years": FUTURE_YEARS}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/predict")
def get_predictions(company_id: int | None = None, year: int | None = None):
    """
    prediction 테이블 조회 API
    - 쿼리: company_id(선택), year(선택)
    - 응답: 행 배열(dict)
    """
    try:
        eng = get_engine()
        q = "SELECT * FROM prediction WHERE 1=1"
        params = {}
        if company_id is not None:
            q += " AND company_id=:cid"; params["cid"] = company_id
        if year is not None:
            q += " AND pred_date LIKE :yy"; params["yy"] = f"{year}-%"
        df = pd.read_sql(q, eng, params=params)
        return df.to_dict(orient="records")
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

# =============================================================