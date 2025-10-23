"""팀 공통 예측 실행기 (2025~2027년 예측, LinearRegression 적용)

동작 방식
---------
1) DB에서 회사별·연도별 scope1/2/3 데이터를 적재 (집계)
2) 회사별로 각 스코프(scope1/2/3)에 대해 연도(정수) → 값 선형회귀(LinearRegression) 학습
   - 학습 데이터가 2개 미만이면: 마지막 관측값을 그대로 사용(보수적 대체)
3) 2025, 2026, 2027년 값을 예측하여 prediction 테이블에 저장
   - horizon='Y', pred_date='YYYY-01-01 00:00:00'

실행 방법
---------
$ cp .env.example .env   # 환경파일 준비
$ pip install -r requirements.txt
$ python smoke_db.py     # 연결 점검
$ python inference.py    # 2025~2027 예측 실행
"""
import pandas as pd
import numpy as np
from sqlalchemy import text
from sklearn.linear_model import LinearRegression
from db_config import get_engine

FUTURE_YEARS = [2025, 2026, 2027]

def load_training_frame() -> pd.DataFrame:
    """data/code/file/company 테이블을 조인하여 연도별 scope 합계를 회사 단위로 적재"""
    eng = get_engine()
    sql = """    SELECT c.id AS company_id, d.year,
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

def fit_predict_series(years: np.ndarray, values: np.ndarray, target_years: list[int]) -> dict[int, float]:
    """연도-값 시계열에 대해 선형회귀 예측(연도→값). 샘플이 2 미만이면 마지막 값 복사."""
    # 결측 제거
    mask = ~np.isnan(values)
    x = years[mask]
    y = values[mask]
    preds = {}
    if len(x) >= 2:
        # (n,1) 형태로 reshape
        X = x.reshape(-1, 1)
        model = LinearRegression()
        model.fit(X, y)
        for ty in target_years:
            preds[ty] = float(model.predict(np.array([[ty]], dtype=float))[0])
    else:
        # 마지막 관측값 보수적 유지
        last_val = float(y[-1]) if len(y) >= 1 else 0.0
        for ty in target_years:
            preds[ty] = last_val
    return preds

def build_predictions(df: pd.DataFrame) -> pd.DataFrame:
    """회사별로 scope1/2/3을 각각 예측 후 행으로 전개."""
    out_rows = []
    for cid, g in df.groupby("company_id"):
        years = g["year"].to_numpy(dtype=float)
        s1 = g["scope1"].to_numpy(dtype=float)
        s2 = g["scope2"].to_numpy(dtype=float)
        s3 = g["scope3"].to_numpy(dtype=float)

        pred_s1 = fit_predict_series(years, s1, FUTURE_YEARS)
        pred_s2 = fit_predict_series(years, s2, FUTURE_YEARS)
        pred_s3 = fit_predict_series(years, s3, FUTURE_YEARS)

        for y in FUTURE_YEARS:
            out_rows.append({
                "company_id": int(cid),
                "pred_scope1": max(pred_s1.get(y, 0.0), 0.0),  # 음수 방지
                "pred_scope2": max(pred_s2.get(y, 0.0), 0.0),
                "pred_scope3": max(pred_s3.get(y, 0.0), 0.0),
                "horizon": "Y",
                "pred_date": f"{y}-01-01 00:00:00"
            })
    return pd.DataFrame(out_rows, columns=["company_id","pred_scope1","pred_scope2","pred_scope3","horizon","pred_date"])

def save_prediction(pred_df: pd.DataFrame):
    eng = get_engine()
    rows = pred_df.to_dict(orient="records")
    sql = text("""        INSERT INTO prediction
          (company_id, pred_scope1, pred_scope2, pred_scope3, horizon, pred_date)
        VALUES
          (:company_id, :pred_scope1, :pred_scope2, :pred_scope3, :horizon, :pred_date)
    """    )
    with eng.begin() as conn:
        conn.execute(sql, rows)

if __name__ == "__main__":
    df = load_training_frame()
    if df.empty:
        print("DB에서 학습용 데이터를 찾을 수 없습니다. (data 테이블 비어있음)")
    else:
        pred = build_predictions(df)
        save_prediction(pred)
        print(f"예측 결과 {len(pred)}건 저장 완료 (연도: {FUTURE_YEARS})")
