### **공통 응답 포맷**

**성공**

```json
{
  "data": {},
  "meta": {
    "requestId": "3c0c9b1e-2a6a-4f63-9a6e-8cd2b4a2a111",
    "timestamp": "2025-08-12T10:00:01Z",
    "executionTimeMs": 34,
    "cached": false
  }
}
```

**실패**

```json
{
  "error": {
    "code": "FILE_TOO_LARGE", // 에러 코드
    "message": "The uploaded file exceeds the 10MB limit.",
    "details": { "limitBytes": 10485760 }
  },
   "meta": {
    "requestId": "3c0c9b1e-2a6a-4f63-9a6e-8cd2b4a2a111",
    "timestamp": "2025-08-12T10:00:01Z",
    "executionTimeMs": 34,
    "cached": false
  }
}
```

- **meta** : 응답 부가 정보 (예: 요청 처리 시간, 캐시 여부)

    | 필드명 | 타입 | 설명 |
    | --- | --- | --- |
    | requestId | String | 요청 식별 ID |
    | timestamp | String (ISO 8601 DateTime, UTC 기준) | 응답 생성 시각 |
    | executionTimeMs | Number | 처리 시간(ms) |
    | cached | Boolean | 캐시 여부 |

- **error** : 요청 처리 중 발생한 오류 정보

    | 필드명       | 타입     | 설명                |
    | --------- | ------ | ----------------- |
    | code    | String | 에러 코드 |
    | message | String | 에러 메시지 |
    | details | Object | 추가 정보 |

- **meta, error 세부 사항 이하 생략**

---

### 로그인

- **Method** : POST (요청)
- **URL** : `/api/company/signin`
    - 입력 :
        - 전송 형식 : `JSON Body`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyPw | String | 회사 로그인 비밀번호 |
        - 예시 :
        
        ```json
        {
          "companyPw" : "P@ssw0rd!"
        }
        ```
        
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | accessToken | String | JWT 액세스 토큰 |
        | refreshToken | String | JWT 리프레시 토큰 (토큰 재발급 시 사용) |
        | tokenType | String | 토큰 타입 (예: "Bearer") |
        | expiresIn | Number | 액세스 토큰 만료까지 남은 시간(초) |
        | expires | String (ISO 8601 DateTime, UTC 기준) | 액세스 토큰 만료 시각 |
        - 예시 :
        
        ```json
        {
          "accessToken": "<JWT_ACCESS>",
          "refreshToken": "<JWT_REFRESH>",
          "expiresIn": 3600,
          "expires": "2025-08-13T05:00:00Z",
          "tokenType": "Bearer"
        }
        ```
        - 출력 : X
        - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류)
---

### 모회사 회원가입

- **Method** : POST (생성)
- **URL** : `/api/company/signup`
    - 입력 :
        - 전송 형식 : `JSON Body`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyId | String | 회사 ID |
        | companyPw | String | 회사 로그인 비밀번호 |
        | companyName | String | 회사명 |
        | companyTier | String | 회사 티어 |
        | companyCategory | String | 회사 분류 |
        - 예시 :
        
        ```json
        Body :
        {
        	"companyId" : "id1",
        	"companyPw" : "P@ssw0rd!",
        	"companyName" : "삼성전자",
        	"companyTier" : "01:모회사",
        	"companyCategory" : "전기"
        }
        ```
        - 출력 : X
        - 성공 응답 : 201 (가입 성공)
        - 실패 응답 : 공통 응답 포맷 참조
            - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 협력사 회원가입 요청

- **Method** : POST (요청)
- **URL** : `/api/company/allow`
    - 입력 :
        - 전송 형식 : `JSON Body`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyId | String | 회사 ID |
        | companyPw | String | 회사 로그인 비밀번호 |
        | companyName | String | 회사명 |
        | companyTier | String | 회사 티어 |
        | companyCategory | String | 회사 분류 |
        - 예시 :
        
        ```json
        Header :
        X-Company-Key : SA8F64aq // 회사 난수 코드
        
        Body :
        {
        	"companyId" : "tier2-001",
        	"companyPw" : "P@ssw0rd!",
        	"companyName" : "자회사A",
        	"companyTier" : "02:자회사",
        	"companyCategory" : "의류"
        }
        ```
        
        - 출력 : X
        - 성공 응답 : 201 (가입 성공)
        - 실패 응답 : 공통 응답 포맷 참조
            - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 회사 정보 수정

- **Method** : PUT (수정)
- **URL** : `/api/company/{companyId}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyPw | String | 회사 로그인 비밀번호 |
        | companyName | String | 회사명 |
        | companyTier | String | 회사 티어 |
        | companyCategory | String | 회사 분류 |
        - URL 예시 : `/api/company/id1`
        - 예시 :
        
        ```json
        {
        	"companyPw" : "P@ssw0rd!",
        	"companyName" : "자회사A",
        	"companyTier" : "02:자회사",
        	"companyCategory" : "의류"
        }
        ```
        
    - 출력 : X
    - 성공 응답 : 200 (수정 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 회사 정보 삭제

- **Method** : DELETE (삭제)
- **URL** : `/api/company/{companyId}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyPw | String | 회사 로그인 비밀번호 |
        | companyName | String | 회사명 |
        | companyTier | String | 회사 티어 |
        | companyCategory | String | 회사 분류 |
        - URL 예시 : `/api/company/id1`
        - 예시 :
        
        ```json
        {
        	"companyPw" : "P@ssw0rd!",
        	"companyName" : "자회사A",
        	"companyTier" : "02:자회사",
        	"companyCategory" : "의류"
        }
        ```
        
    - 출력 : X
    - 성공 응답 : 200 (삭제성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### CSV / Excel 파일 업로드

- **Method** : POST (생성)
- **URL** : `/api/file/{companyId}`
    - 입력
        - 전송 형식 : `Path Parameter` + `multipart/form-data`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | file | binary | 파일 바이너리 |
            | fileName | String | 파일 이름 |
        - URL 예시 : `/api/company/id1`
        - 예시 :
        
        ```makefile
        file : (binary data)
        fileName : uploaded_2025.xlsx
        ```
        
    - 출력
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | status | String | 상태 (COMPLETED | FAIL) |
        - 예시 :
        
        ```json
        {
          "data": {
            "status": "COMPLETED"
          },
          "meta": {}
        }
        ```
        
    - 성공 응답 : 201 (업로드 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)


---

### CSV / Excel 파일 업로드 조회

- **URL** : `/api/file/{companyId}`
    - 입력
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | fileType | String | 파일 타입 |
        - URL 예시 1 : `/api/file/id1?fileType=excel`
        - URL 예시 2  : `/api/file/id1?fileType=csv`
    - 출력
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | fileName | String | 파일 이름 |
            | status | String | 업로드 상태 |
            | uploadedAt | String 
            (ISO 8601 DateTime, UTC 기준) | 업로드 시간 |
        - 예시 :
        
        ```json
        {
          "data": [
            {
              "fileName": "excel_2025.xlsx",
              "status": "COMPLETED",
              "uploadedAt": "2025-08-12T10:00:00Z"
            }
          ],
          "meta": {}
        }
        ```
        
    - 성공 응답 : 200 (조회 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### CSV / Excel 파일 업로드 수정

- **Method** : PUT (수정)
- **URL** : `/api/file/{companyId}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
        - URL 예시 : `/api/file/id1`
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | status | String | 업로드 상태 |
        - 예시 :
        
        ```json
        {
          "data": {
            "status": "COMPLETED"
          },
          "meta": {}
        }
        ```
        
    - 성공 응답 : 200 (수정 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### CSV / Excel 파일 업로드 삭제

- **Method** : DELETE (삭제)
- **URL** : `/api/file/{companyId}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
        - URL 예시 : `/api/file/id1`
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | status | String | 업로드 상태 |
        - 예시 :
        
        ```json
        {
          "data": {
            "status": "COMPLETED"
          },
          "meta": {}
        }
        ```
        
    - 성공 응답 : 200 (삭제 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 입력된 데이터 기반 지표별 그래프 데이터 조회

- **Method** : GET (조회)
- **URL** : `/api/data/{companyId}/metrics?from=2025-01-01&to=2025-03-31&metrics=metric1,metric2`
    - 입력
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyId | String | 회사 ID (경로 변수) |
        | from | String (ISO 8601 Date, YYYY-MM-DD) | 조회 시작일 |
        | to | String (ISO 8601 Date, YYYY-MM-DD) | 조회 종료일 | (쉼표로 구분, 예: metric1,metric2) |
        - URL 예시 : `/api/data/id1/metrics?from=2025-01-01&to=2025-03-31&metrics=metric1,metric2`
    - 출력
        - 응답 형식 : `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | from | String (ISO 8601 Date, YYYY-MM-DD) | 조회 시작일 |
        | to | String (ISO 8601 Date, YYYY-MM-DD) | 조회 종료일 |
        | metrics | Array | 요청된 지표 이름 목록 |
        | data | Array | 지표별 데이터 값 |
        - 예시 :
            
            ```json
            {
              "data": { // API 응답의 전체 결과를 감싸는 최상위 데이터 영역
                "from": "2025-01-01",
                "to": "2025-03-31",
                "metrics": ["metric1", "metric2"],
                "data": [ // 지표별(metric) 값 목록을 담는 배열
                  {
                    "metric": "metric1",
                    "values": [
                      { "date": "2025-01-01", "value": 123 },
                      { "date": "2025-01-02", "value": 456 }
                    ]
                  },
                  {
                    "metric": "metric2",
                    "values": [
                      { "date": "2025-01-01", "value": 789 },
                      { "date": "2025-01-02", "value": 999 }
                    ]
                  }
                ]
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (조회 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 입력된 데이터 기반 지표별 그래프 데이터 수정

**Method** : PUT (수정)

- **URL** : `/api/data/{companyId}/metrics?metrics={metric}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `Query Parameter`  + `json body`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | metrics | String | 수정할 지표 이름 목록 (쉼표로 구분, 예: metric1,metric2) |
            | date | String (ISO 8601 Date, YYYY-MM-DD) | 대상 날짜 |
            | value | Number | 지표별 값 |
        - URL 예시 : `/api/data/{companyId}/metrics?metrics=metric1,metric2`
        - 예시 :
            
            ```json
            {
              "metrics": ["metric1", "metric2"],
              "data": [
                { "date": "2025-01-01", "value": 321 },
                { "date": "2025-01-02", "value": 654 }
              ]
            }
            ```
            
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | metrics | Array | 요청된 지표 이름 목록 |
            | data | Array | 지표별 데이터 값 |
        - 예시 :
            
            ```json
            {
              "data": {
                "metrics": ["metric1", "metric2"],
                "data": [
                  {
                    "metric": "metric1",
                    "values": [
                      { "date": "2025-01-01", "value": 321 },
                      { "date": "2025-01-02", "value": 654 }
                    ]
                  },
                  {
                    "metric": "metric2",
                    "values": [
                      { "date": "2025-01-01", "value": 321 },
                      { "date": "2025-01-02", "value": 654 }
                    ]
                  }
                ]
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (수정 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 입력된 데이터 기반 지표별 그래프 데이터 삭제

**Method** : DELETE (삭제)

- **URL** : `/api/data/{companyId}/metrics?metrics={metric}`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | metrics | String | 삭제할 지표 이름 목록
            (쉼표로 구분, 예: metric1,metric2) |
        - URL 예시 : `/api/data/id1/metrics?metrics=metric1,metric2`
        - 예시 :
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | status | String | 상태 (COMPLETED | FAIL) |
        - 예시 :
            
            ```json
            {
              "data": { "status": "COMPLETED" },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (삭제 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 머신러닝 기반 예측 그래프 데이터 등록

- **Method** : POST (생성)
- **URL** : `/api/ml/{companyId}/prediction`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `application/json`
        - 필드 :
        
        | 필드명 | 타입 | 설명 |
        | --- | --- | --- |
        | companyId | String | 회사 ID (경로 변수) |
        | metrics (선택) | Array | 저장할 지표 목록(생략 시 `data[].metric`에서 자동 수집) |
        | granularity (선택) | String | 집계 주기 (`D`,`M`,`Q`,`Y`) |
        | model (선택) | Object | 모델 정보 `{ id, name, version }` |
        | options.conflictMode (선택) | String | 충돌 처리: `skip` | `overwrite` | `upsert` *(기본 `upsert`)* |
        | options.dryRun (선택) | Boolean | 검증만 수행(저장 안 함), 기본 `false` |
        | data | Array | 지표별 **예측값** 목록 |
        | data[].metric | String | 지표 이름 |
        | data[].forecast | Array | 날짜별 예측값 목록 |
        | data[].forecast[].date | String (ISO 8601 Date, YYYY-MM-DD) | 예측 날짜 |
        | data[].forecast[].value | Number | 예측값 |
        | data[].forecast[].lower (선택) | Number | 하한값 |
        | data[].forecast[].upper (선택) | Number | 상한값 |
        | data[].forecast[].confidence (선택) | Number | 신뢰도(0~1) |
        - URL 예시 : `/api/ml/id1/prediction`
        - 예시 :
        
        ```json
        {
          "metrics": ["metric1", "metric2"],
          "granularity": "D",
          "model": { "id": "ml-2025-08-01-001", "name": "xgboost_v1", "version": "1.2.0" },
          "options": { "conflictMode": "upsert", "dryRun": false },
          "data": [
            {
              "metric": "metric1",
              "forecast": [
                { "date": "2025-01-03", "value": 470, "lower": 450, "upper": 490, "confidence": 0.9 },
                { "date": "2025-01-04", "value": 500 }
              ]
            },
            {
              "metric": "metric2",
              "forecast": [
                { "date": "2025-01-03", "value": 810 },
                { "date": "2025-01-04", "value": 830 }
              ]
            }
          ]
        }
        ```
        
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | status | String | 상태 (COMPLETED | FAIL) |
            | metrics | Array | 저장된 지표 목록 |
            | from | String (ISO 8601 Date, YYYY-MM-DD) | 저장된 예측 시작일 |
            | to | String (ISO 8601 Date, YYYY-MM-DD) | 저장된 예측 종료일 |
            | createdCount | Number | 새로 저장된 건수 |
            | updatedCount | Number | 갱신된 건수 (upsert/overwrite일 때) |
        - 예시 :
            
            ```json
            {
              "data": {
                "status": "COMPLETED",
                "metrics": ["metric1", "metric2"],
                "from": "2025-01-03",
                "to": "2025-03-31",
                "createdCount": 118,
                "updatedCount": 0
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 201 (생성 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 머신러닝 기반 예측 그래프 데이터 조회

- **Method** : GET (조회)
- **URL** : `/api/ml/{companyId}/predictions?from=2025-01-01&to=2025-03-31&metrics=metric1,metric2[&includeActual=true&includeForecast=true]`
    - 입력
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | from | String (ISO 8601 Date, YYYY-MM-DD) | 조회 시작일 |
            | to | String (ISO 8601 Date, YYYY-MM-DD) | 조회 종료일 |
            | metrics | String | 조회할 지표 이름 목록
            (쉼표로 구분, 예: metric1,metric2) |
            | includeActual (선택) | Boolean | 실측 포함 여부, 기본 true |
            | includeForecast (선택) | Boolean | 예측 포함 여부, 기본 true |
        - URL 예시 : `/api/ml/id1/predictions?from=2025-01-01&to=2025-03-31&metrics=metric1,metric2&includeActual=true&includeForecast=true`
    - 출력
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | from | String (ISO 8601 Date, YYYY-MM-DD) | 조회 시작일 |
            | to | String (ISO 8601 Date, YYYY-MM-DD) | 조회 종료일 |
            | metrics | Array | 요청된 지표 이름 목록 |
            | data | Array | 지표별 데이터 값 (옵션에 따라 actual/forecast) |
        - 예시 :
            
            ```json
            {
              "data": {
                "from": "2025-01-01",
                "to": "2025-03-31",
                "metrics": ["metric1", "metric2"],
                "data": [
                  {
                    "metric": "metric1",
                    "actual": [
                      { "date": "2025-01-01", "value": 123 },
                      { "date": "2025-01-02", "value": 456 }
                    ],
                    "forecast": [
                      { "date": "2025-01-03", "value": 470 },
                      { "date": "2025-01-04", "value": 500 }
                    ]
                  },
                  {
                    "metric": "metric2",
                    "actual": [
                      { "date": "2025-01-01", "value": 789 },
                      { "date": "2025-01-02", "value": 999 }
                    ],
                    "forecast": [
                      { "date": "2025-01-03", "value": 810 },
                      { "date": "2025-01-04", "value": 830 }
                    ]
                  }
                ]
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (조회 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 머신러닝 기반 예측 그래프 데이터 삭제

- **Method** : DELETE (삭제)
- **URL** :  `/api/ml/{companyId}/predictions?metrics=metric1,metric2[&includeActual=true&includeForecast=true]`
    - 입력 :
        - 전송 형식 : `Path Parameter` + `Query Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | metrics | String | 삭제할 지표 이름 목록 (쉼표로 구분, 예: metric1,metric2) |
            | includeActual (선택) | Boolean | 실측 데이터 삭제 포함 여부, 기본 true |
            | includeForecast (선택) | Boolean | 예측 데이터 삭제 포함 여부, 기본 true |
        - 예시 : `/api/ml/id1/predictions?metrics=metric1,metric2&includeActual=true&includeForecast=true`
    - 출력 :
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | status | String | 상태 (COMPLETED | FAIL) |
            | metrics | Array | 삭제된 지표 목록 |
            | deletedCount | Number | 삭제된 데이터 건수 |
        - 예시 :
            
            ```json
            {
              "data": {
                "status": "COMPLETED",
                "metrics": ["metric1", "metric2"],
                "deletedCount": 240
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (삭제 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---

### 1,2,3차 회사 조회(트리)

- **Method** : GET (조회)
- **URL** :  `/api/company/{companyId}/suppliers`
    - 입력
        - 전송 형식 : `Query Parameter` + `Path Parameter`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | tier | String | 조회할 계층(예: `1,2,3`)
            *옵션, 미지정 시 전체* |
        - URL 예시 : `/api/company/id1/suppliers?tier=1,2,3`
    - 출력
        - 응답 형식 : `application/json`
        - 필드 :
            
            
            | 필드명 | 타입 | 설명 |
            | --- | --- | --- |
            | companyId | String | 회사 ID (경로 변수) |
            | companyName | String | 회사명 |
            | suppliers | Array | 하위 협력사 목록 |
            | tier | String | 조회할 계층 |
        - 예시 :
            
            ```json
            {
              "data": {
                "companyId": "id1",
                "companyName": "삼성전자",
                "tier": 1,
                "suppliers": [
                  {
                    "companyId": "tier2-001",
                    "companyName": "자회사A",
                    "tier": 2,
                    "children": [
                      {
                        "companyId": "tier3-001",
                        "companyName": "협력사A",
                        "tier": 3
                      }
                    ]
                  },
                  {
                    "companyId": "tier2-002",
                    "companyName": "자회사B",
                    "tier": 2,
                    "children": [
                      {
                        "companyId": "tier3-002",
                        "companyName": "협력사B",
                        "tier": 3
                      }
                    ]
                  }
                ]
              },
              "meta": {}
            }
            ```
            
    - 성공 응답 : 200 (조회 성공)
    - 실패 응답 : 공통 응답 포맷 참조
        - 400 (클라이언트 요청 오류), 500(서버 오류)

---









