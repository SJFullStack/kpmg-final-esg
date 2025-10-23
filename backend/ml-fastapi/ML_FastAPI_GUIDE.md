# ESG ML FastAPI (v2)

## 실행 방법
### 1) 로컬 실행
```bash
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
# http://localhost:8000/docs 에서 테스트
```

### 2) Docker 실행
```bash
docker build -t esg-ml:latest .
docker run --rm -p 8000:8000 -e MODEL_PATH=models/esg_rf.pkl esg-ml:latest
```

### 3) 예시 요청
```bash
curl -s -X POST http://localhost:8000/predict   -H 'Content-Type: application/json'   -d '{
    "company_id": 1,
    "company_code": "ACME01",
    "horizon": "Y",
    "predict_years": [2025, 2026, 2027],
    "targets": [{"metric": "scope1"}, {"metric": "scope2"}, {"metric": "scope3"}],
    "history": [
      {"company_code":"ACME01","year":2022,"scope1":1000,"scope2":500,"scope3":2000,"reduction_amount":100,"offset_amount":50,"sales_krw_100m":300,"debt_krw_100m":120},
      {"company_code":"ACME01","year":2023,"scope1":950,"scope2":480,"scope3":1950,"reduction_amount":120,"offset_amount":60,"sales_krw_100m":320,"debt_krw_100m":110},
      {"company_code":"ACME01","year":2024,"scope1":900,"scope2":460,"scope3":1900,"reduction_amount":140,"offset_amount":70,"sales_krw_100m":340,"debt_krw_100m":100}
    ]
  }' | jq .
```
