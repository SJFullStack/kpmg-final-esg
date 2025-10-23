# API 명세서 (표 기반 · 초안)

## 0. 공통 규칙

### 0.1 Content-Type
- 요청: `application/json` (파일 업로드 시 `multipart/form-data`)
- 응답: `application/json`

### 0.2 인증/인가
- 인증: `Authorization: Bearer <JWT>`
- 권한: `ROLE_ROOT`(모회사), `ROLE_CHILD`(자/협력사), `ROLE_ADMIN`(시스템)

### 0.3 공통 응답 래퍼
- 성공: `data` + `meta(requestId, timestamp, executionTimeMs, cached)`
- 실패: `error(code, message, details)` + `meta(...)`

### 0.4 표기 규칙
- **필수**: Y / N
- 타입: String · Number · Boolean · Date(YYYY-MM-DD) · DateTime(ISO 8601) · Array · Object

---

## 1. 인증 / 회사

### 1.1 로그인
| 항목 | 내용 |
|---|---|
| Path | `/api/company/signin` |
| Method | POST |
| Auth | 없음 |
| Role | - |
| 설명 | 회사 비밀번호로 로그인하여 JWT 발급 |

**Request Body**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyPw | String | Y | 회사 로그인 비밀번호 |

**Response Fields**
| 필드명 | 타입 | 설명 |
|---|---|---|
| accessToken | String | JWT 액세스 토큰 |
| refreshToken | String | JWT 리프레시 토큰 |
| tokenType | String | 토큰 타입(Bearer) |
| expiresIn | Number | 액세스 토큰 만료까지 남은 초 |
| expires | DateTime | 액세스 토큰 만료 시각(UTC) |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 성공 |
| 400 | 파라미터 오류 |
| 401 | 인증 실패 |

---

### 1.2 모회사 회원가입
| 항목 | 내용 |
|---|---|
| Path | `/api/company/signup` |
| Method | POST |
| Auth | 없음 |
| Role | - |
| 설명 | 모회사 최초 계정 생성 |

**Request Body**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyId | String | Y | 회사 ID(로그인 식별자) |
| companyPw | String | Y | 로그인 비밀번호 |
| companyName | String | Y | 회사명 |
| companyTier | String | Y | 티어 코드(`01:모회사`) |
| companyCategory | String | Y | 산업/카테고리 |

**Response**
| 코드 | 의미 |
|---|---|
| 201 | 생성 성공 |
| 400 | 파라미터/중복 오류 |
| 500 | 서버 오류 |

---

### 1.3 협력사 회원가입 요청
| 항목 | 내용 |
|---|---|
| Path | `/api/company/allow` |
| Method | POST |
| Auth | 없음 |
| Role | - |
| 설명 | 협력사가 본사 키로 가입 요청(승인 전 상태) |

**Headers**
| 헤더명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| X-Company-Key | String | Y | 본사 난수 코드(OTP 유사) |

**Request Body**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyId | String | Y | 협력사 ID |
| companyPw | String | Y | 로그인 비밀번호 |
| companyName | String | Y | 회사명 |
| companyTier | String | Y | `02:자회사`/`03:협력사` 등 |
| companyCategory | String | Y | 산업/카테고리 |

**Response / Status**
| 코드 | 의미 |
|---|---|
| 201 | 요청 수리(대기) |
| 400 | 키/파라미터 오류 |
| 401 | 키 인증 실패 |
| 500 | 서버 오류 |

---

### 1.4 회사 정보 수정
| 항목 | 내용 |
|---|---|
| Path | `/api/company/{companyId}` |
| Method | PUT |
| Auth | 필요 |
| Role | `ROLE_ROOT`(타회사), 본인수정은 `ROLE_CHILD` 허용 정책 가능 |
| 설명 | 회사 정보/티어/승인상태 등 수정 |

**Path Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyId | String | Y | 대상 회사 ID |

**Request Body (예시 필드)**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyPw | String | N | 변경 비밀번호 |
| companyName | String | N | 회사명 |
| companyTier | String | N | 티어 코드 |
| companyCategory | String | N | 산업/카테고리 |
| aprvCd | String | N | 승인코드(401요청/402승인/403반려) |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 수정 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |
| 404 | 대상 없음 |

---

### 1.5 회사 삭제
| 항목 | 내용 |
|---|---|
| Path | `/api/company/{companyId}` |
| Method | DELETE |
| Auth | 필요 |
| Role | `ROLE_ROOT` |
| 설명 | 회사 계정 및 연관 리소스(정책에 따름) 삭제 |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 삭제 성공 |
| 403 | 권한 없음 |
| 404 | 대상 없음 |

---

### 1.6 1·2·3차 회사 트리 조회
| 항목 | 내용 |
|---|---|
| Path | `/api/company/{companyId}/suppliers` |
| Method | GET |
| Auth | 필요 |
| Role | `ROLE_ROOT` 기본, 또는 자사 트리만 `ROLE_CHILD` |
| 설명 | 회사-자회사-협력사 트리 조회 |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| tier | String | N | 조회 계층(`1,2,3`), 미지정 시 전체 |

**Response Fields (요지)**  
최상위 회사 정보 + `suppliers[]`(children 재귀)
| 필드명 | 타입 | 설명 |
|---|---|---|
| companyId | String | 루트 회사 ID |
| companyName | String | 회사명 |
| tier | Number | 계층(1/2/3) |
| suppliers | Array | 하위 회사 목록(children) |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 조회 성공 |
| 403 | 권한 없음 |
| 404 | 대상 없음 |

---

## 2. 파일 업로드

### 2.1 업로드 생성
| 항목 | 내용 |
|---|---|
| Path | `/api/file/{companyId}` |
| Method | POST |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | CSV/XLSX 파일 업로드 및 파싱/적재 트리거 |

**Path Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| companyId | String | Y | 소유 회사 ID |

**FormData**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| file | binary | Y | 파일 바이너리 |
| fileName | String | Y | 원본 파일명 |

**Response Fields**
| 필드명 | 타입 | 설명 |
|---|---|---|
| status | String | `COMPLETED`/`FAIL` |

**Status**
| 코드 | 의미 |
|---|---|
| 201 | 업로드 성공 |
| 400 | 형식/용량/스키마 오류 |
| 413 | 파일 용량 초과 |
| 415 | 미지원 타입 |

---

### 2.2 업로드 목록 조회
| 항목 | 내용 |
|---|---|
| Path | `/api/file/{companyId}` |
| Method | GET |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 회사별 업로드 이력 조회 |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| fileType | String | N | `excel`/`csv` 필터 |

**Response Item**
| 필드명 | 타입 | 설명 |
|---|---|---|
| fileName | String | 파일 이름 |
| status | String | 업로드 상태 |
| uploadedAt | DateTime | 업로드 시각 |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 조회 성공 |
| 403 | 권한 없음 |

---

### 2.3 업로드 삭제
| 항목 | 내용 |
|---|---|
| Path | `/api/file/{companyId}` |
| Method | DELETE |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 업로드/적재 이력 삭제(정책에 따름) |

**Response Fields**
| 필드명 | 타입 | 설명 |
|---|---|---|
| status | String | `COMPLETED`/`FAIL` |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 삭제 성공 |
| 403 | 권한 없음 |
| 404 | 대상 없음 |

---

## 3. 실측 데이터 (그래프)

### 3.1 지표별 데이터 조회
| 항목 | 내용 |
|---|---|
| Path | `/api/data/{companyId}/metrics` |
| Method | GET |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 기간·지표별 값 조회(그래프/카드용) |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| from | Date | Y | 조회 시작일(YYYY-MM-DD) |
| to | Date | Y | 조회 종료일(YYYY-MM-DD) |
| metrics | String | Y | 쉼표 구분 지표 목록(ex. `scope1,scope2,total`) |

**Response Item(요지)**
| 필드명 | 타입 | 설명 |
|---|---|---|
| metric | String | 지표명 |
| values | Array | [{date, value}] |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 조회 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |

---

### 3.2 지표 데이터 수정
| 항목 | 내용 |
|---|---|
| Path | `/api/data/{companyId}/metrics` |
| Method | PUT |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 지표/기간의 값 수정(부분 갱신) |

**Request Body**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| metrics | Array(String) | Y | 수정할 지표 목록 |
| data | Array(Object) | Y | `{date, value}` 목록 |

**Response**
| 필드명 | 타입 | 설명 |
|---|---|---|
| metrics | Array(String) | 적용된 지표 |
| data | Array(Object) | 수정 후 값 |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 수정 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |

---

### 3.3 지표 데이터 삭제
| 항목 | 내용 |
|---|---|
| Path | `/api/data/{companyId}/metrics` |
| Method | DELETE |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 지표별 값 삭제 |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| metrics | String | Y | 삭제 지표 목록(쉼표 구분) |

**Response**
| 필드명 | 타입 | 설명 |
|---|---|---|
| status | String | `COMPLETED`/`FAIL` |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 삭제 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |

---

## 4. 머신러닝 예측

### 4.1 예측 저장
| 항목 | 내용 |
|---|---|
| Path | `/api/ml/{companyId}/prediction` |
| Method | POST |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 지표별 예측값 저장(충돌정책: skip/overwrite/upsert) |

**Request Body**
| 필드명 | 타입 | 필수 | 설명 |
|---|---|---|---|
| metrics | Array(String) | N | 생략 시 data[].metric 자동 추출 |
| granularity | String | N | `D`/`M`/`Q`/`Y` |
| model | Object | N | `{id,name,version}` |
| options.conflictMode | String | N | `skip`/`overwrite`/`upsert`(기본) |
| options.dryRun | Boolean | N | 저장 없이 검증 |
| data | Array(Object) | Y | 각 metric의 예측 시계열 |

**Response**
| 필드명 | 타입 | 설명 |
|---|---|---|
| status | String | `COMPLETED`/`FAIL` |
| metrics | Array(String) | 저장된 지표 목록 |
| from | Date | 저장 시작일 |
| to | Date | 저장 종료일 |
| createdCount | Number | 신규 생성 건수 |
| updatedCount | Number | 갱신 건수 |

**Status**
| 코드 | 의미 |
|---|---|
| 201 | 저장 성공 |
| 400 | 파라미터/스키마 오류 |
| 403 | 권한 없음 |

---

### 4.2 예측 조회
| 항목 | 내용 |
|---|---|
| Path | `/api/ml/{companyId}/predictions` |
| Method | GET |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 기간·지표별 예측/실측 조회 |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| from | Date | Y | 시작일 |
| to | Date | Y | 종료일 |
| metrics | String | Y | 쉼표 구분 지표 |
| includeActual | Boolean | N | 실측 포함(기본 true) |
| includeForecast | Boolean | N | 예측 포함(기본 true) |

**Response Item(요지)**
| 필드명 | 타입 | 설명 |
|---|---|---|
| metric | String | 지표명 |
| actual | Array | [{date,value}] · 옵션 |
| forecast | Array | [{date,value,lower,upper,confidence}] · 옵션 |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 조회 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |

---

### 4.3 예측 삭제
| 항목 | 내용 |
|---|---|
| Path | `/api/ml/{companyId}/predictions` |
| Method | DELETE |
| Auth | 필요 |
| Role | `ROLE_ROOT`/`ROLE_CHILD`(자사) |
| 설명 | 지표별 예측(및 옵션 시 실측) 삭제 |

**Query Params**
| 이름 | 타입 | 필수 | 설명 |
|---|---|---|---|
| metrics | String | Y | 삭제 지표 목록 |
| includeActual | Boolean | N | 실측 삭제 포함 여부(기본 true) |
| includeForecast | Boolean | N | 예측 삭제 포함 여부(기본 true) |

**Response**
| 필드명 | 타입 | 설명 |
|---|---|---|
| status | String | `COMPLETED`/`FAIL` |
| metrics | Array(String) | 삭제된 지표 목록 |
| deletedCount | Number | 삭제 건수 |

**Status**
| 코드 | 의미 |
|---|---|
| 200 | 삭제 성공 |
| 400 | 파라미터 오류 |
| 403 | 권한 없음 |

---

## 부록 A. 에러 코드 예시(권장)
| 코드 | HTTP | 설명 |
|---|---|---|
| AUTH_INVALID_CREDENTIAL | 401 | 로그인 실패 |
| UNAUTHORIZED | 401 | 토큰 없음/만료 |
| FORBIDDEN | 403 | 권한 없음 |
| VALIDATION_FAILED | 400 | 파라미터 검증 실패 |
| NOT_FOUND | 404 | 대상 없음 |
| CONFLICT | 409 | 중복/충돌 |
| FILE_TOO_LARGE | 413 | 업로드 용량 초과 |
| UNSUPPORTED_FILE_TYPE | 415 | 미지원 타입 |
| PARSE_FAILED | 400 | 파일 파싱 실패 |
| INTERNAL_ERROR | 500 | 서버 오류 |
