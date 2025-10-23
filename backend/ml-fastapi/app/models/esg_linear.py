"""
esg_linear.py
- ESG 연차 예측 모델 (LinearRegression): 2025~2027 예측 후 prediction 테이블 저장
- 직렬화 모델 파일(pkl/joblib) 없음
- DB에서 scope1/2/3 연도별 데이터를 집계 → 회사별 선형회귀 학습 → 미래연도 예측
- 학습 표본이 2개 미만이면 마지막 관측값 유지(보수적)

필수: db_config.get_engine() 제공
"""

from __future__ import annotations
import numpy as np
import pandas as pd
from sqlalchemy import text
from sklearn.linear_model import LinearRegression
from ..db_config import get_engine

FUTURE_YEARS = [2025, 2026, 2027]


# --- 데이터 적재 -----------------------------------------------------------
def load_training_frame() -> pd.DataFrame:
    """data/code/file/company 조인으로 회사별·연도별 scope1/2/3 합계 적재"""
    eng = get_engine()
    sql = """
        SELECT c.id AS company_id, d.year,
               SUM(CASE WHEN cm.cd_name='scope1' THEN d.value ELSE 0 END) AS scope1,
               SUM(CASE WHEN cm.cd_name='scope2' THEN d.value ELSE 0 END) AS scope2,
               SUM(CASE WHEN cm.cd_name='scope3' THEN d.value ELSE 0 END) AS scope3
          FROM data d
          JOIN code cm ON d.type_cd_id = cm.cd_id
          JOIN file f  ON d.file_id = f.id
          JOIN company c ON f.company_id = c.id
         WHERE cm.cd_group='METRIC'
         GROUP BY c.id, d.year
         ORDER BY c.id, d.year
    """
    return pd.read_sql(sql, eng)


# --- 예측 로직 ------------------------------------------------------------
def _fit_predict_series(years: np.ndarray, values: np.ndarray, targets: list[int]) -> dict[int, float]:
    """연도→값 회귀. 샘플 < 2면 마지막 값 유지."""
    mask = ~np.isnan(values)
    x = years[mask]
    y = values[mask]
    preds: dict[int, float] = {}
    if len(x) >= 2:
        X = x.reshape(-1, 1)
        model = LinearRegression()
        model.fit(X, y)
        for ty in targets:
            preds[ty] = float(model.predict(np.array([[ty]], dtype=float))[0])
    else:
        last_val = float(y[-1]) if len(y) else 0.0
        for ty in targets:
            preds[ty] = last_val
    return preds


def build_predictions(df: pd.DataFrame, years: list[int] | None = None) -> pd.DataFrame:
    """회사별로 scope1/2/3 각각 예측 후 행으로 전개하여 DataFrame 반환"""
    targets = years or FUTURE_YEARS
    out = []
    for cid, g in df.groupby("company_id"):
        yrs = g["year"].to_numpy(dtype=float)
        s1  = g["scope1"].to_numpy(dtype=float)
        s2  = g["scope2"].to_numpy(dtype=float)
        s3  = g["scope3"].to_numpy(dtype=float)

        pred_s1 = _fit_predict_series(yrs, s1, targets)
        pred_s2 = _fit_predict_series(yrs, s2, targets)
        pred_s3 = _fit_predict_series(yrs, s3, targets)

        for y in targets:
            out.append({
                "company_id": int(cid),
                "pred_scope1": max(pred_s1.get(y, 0.0), 0.0),
                "pred_scope2": max(pred_s2.get(y, 0.0), 0.0),
                "pred_scope3": max(pred_s3.get(y, 0.0), 0.0),
                "horizon": "Y",
                "pred_date": f"{y}-01-01 00:00:00",
            })
    return pd.DataFrame(out, columns=[
        "company_id","pred_scope1","pred_scope2","pred_scope3","horizon","pred_date"
    ])


# --- 저장 -----------------------------------------------------------------
def save_prediction(pred_df: pd.DataFrame) -> int:
    """prediction 테이블에 insert"""
    eng = get_engine()
    rows = pred_df.to_dict(orient="records")
    sql = text("""
        INSERT INTO prediction
            (company_id, pred_scope1, pred_scope2, pred_scope3, horizon, pred_date)
        VALUES
            (:company_id, :pred_scope1, :pred_scope2, :pred_scope3, :horizon, :pred_date)
    """)
    with eng.begin() as conn:
        conn.execute(sql, rows)
    return len(rows)


# --- 엔트리 포인트 --------------------------------------------------------
def run_predictions(years: list[int] | None = None) -> int:
    """전체 실행: 데이터 로드 → 예측 → DB 저장 → 저장 건수 반환"""
    df = load_training_frame()
    if df.empty:
        raise RuntimeError("DB에 학습용 데이터가 없습니다(data 테이블 비어있음)")
    pred = build_predictions(df, years=years)
    return save_prediction(pred)
