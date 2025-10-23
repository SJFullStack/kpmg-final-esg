# API 인벤토리(Controller별)

> 기준: 사용자가 제공한 현재 소스의 컨트롤러들 (Auth, Code, Company, CompanyAdmin, Data, File, Prediction). 
> 응답 래퍼는 `CommonResponse<T>`를 표기, 미사용 시 *raw*로 표기. 각 행의 **기능** 칼럼에 실제 동작을 간단·명확히 설명했습니다.

---

## 1) AuthController (`/api/auth`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| POST | `/refresh` | `RefreshTokenRequest` (body) | `CommonResponse<TokenResponse>` (200) | (JWT 불필요) | **리프레시 토큰으로 새 액세스 토큰 재발급.** 만료 직전 혹은 만료 후 재로그인 없이 갱신할 때 사용. |

---

## 2) CodeController (`/api/code`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| GET | `/` | `group` (query, String) | `CommonResponse<List<CodeResponse>>` | - | **특정 코드 그룹에 속한 코드 목록 조회.** 예) `COMPANY_TIER`, `CATEGORY`, `STATE` 등. |
| GET | `/{id}` | `id` (path, Long) | `CommonResponse<CodeResponse>` | - | **cd_id(내부 식별자)로 단일 코드 조회.** 프런트가 cd_id를 이미 알고 있을 때 단건 조회. |
| GET | `/{group}/{code}` | `group` (path, String), `code` (path, int) | `CommonResponse<CodeResponse>` | - | **그룹명 + 코드번호로 코드 조회.** 예) `COMPANY_TIER/101` → 모회사. |

---

## 3) CompanyAdminController (`/api/company/admin`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| GET | `/pending` | - | `CommonResponse<List<CompanyResponse>>` | **`X-Company-Key` (HQ)** | **모회사 기준 자회사 가입 ‘승인 대기’ 목록 조회.** 본사키(aprv_cd)로 HQ 인증. |
| PATCH | `/approve/{childId}` | `childId` (path, Long) | `CommonResponse<CompanyResponse>` | **`X-Company-Key`** | **지정된 자회사 가입요청 승인.** 자회사 상태를 승인 완료로 변경. |
| PATCH | `/reject/{childId}` | `childId` (path), `reason` (query, optional) | `CommonResponse<CompanyResponse>` | **`X-Company-Key`** | **지정된 자회사 가입요청 반려.** 선택적 사유를 기록 가능. |
| POST | `/hq-key/rotate` | `HqKeyRotateRequest` (body) | `CommonResponse<Void>` | **`X-Company-Key`** | **본사키(aprv_cd) 교체.** 이후 자회사 가입/관리 시 새 키 사용. |

---

## 4) CompanyController (`/api/company`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| POST | `/signup/hq` | `CompanySignupRequest` | `CommonResponse<CompanyResponse>` (201) | - | **모회사 신규 가입.** 티어가 모회사 코드로 설정된 회사 생성. |
| POST | `/signup/child` | header **`X-Company-Key`**, `CompanySignupRequest` | `CommonResponse<CompanyResponse>` (201) | **`X-Company-Key`** | **자회사 가입 ‘요청’ 등록.** 지정된 본사키로 상위(HQ) 인증, 초기 상태는 승인 대기. |
| POST | `/signup` | `CompanySignupRequest` | `CommonResponse<CompanyResponse>` (201) | - | **통합 가입 엔드포인트(옵션).** 환경에 따라 HQ/Child 공용으로 사용할 때. |
| POST | `/signin` | `CompanySigninRequest` | `CommonResponse<TokenResponse>` (200) | - | **회사 로그인.** 승인완료 상태만 성공, 액세스/리프레시 토큰 발급. |
| PUT | `/{companyId}` | `companyId` (path), `CompanySignupRequest` | `CommonResponse<CompanyResponse>` | JWT 권장 | **회사 정보 수정.** 회사명/연락처/부서/코드 등 프로필 성격 필드 업데이트. |
| DELETE | `/{companyId}` | `companyId` (path) | `CommonResponse<Void>` | JWT 권장 | **회사 삭제.** 비즈니스 규칙에 따라 실제 삭제/논리 삭제 구현. |
| GET | `/` | - | `CommonResponse<List<CompanyResponse>>` | JWT 권장 | **회사 목록 조회.** 일반적으로 승인 완료 등 ‘가시’ 조건에 맞춘 결과를 반환. |
| GET | `/me` | - | `CommonResponse<CompanyResponse>` | **JWT** | **현재 토큰에 매핑된 ‘내 회사’ 정보 단건 조회.** 마이페이지용. |

---

## 5) DataController (`/api/data`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| POST | `/` | `DataCreateRequest` (body) | `CommonResponse<Void>` (201) | JWT 권장 | **실측(원천) 데이터 저장.** 연도/지표(metric)/값 등의 배치를 요청 본문으로 수신하여 적재. |
| GET | `/{companyId}` | `companyId` (path), `from`/`to` (query, int, 기본 0), `metrics` (CSV Long) | `CommonResponse<List<DataLoadResponse>>` | JWT 권장 | **실측 데이터 조회.** 회사/연도 구간/특정 지표 목록으로 필터링해 반환. |

---

## 6) FileController (`/api/files`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| POST | `/{companyId}` | multipart: `file`, optional `meta` (`FileUploadMetaRequest`) | `CommonResponse<FileItemResponse>` | **JWT** & companyId 가드 | **파일 업로드.** CSV/XLS/XLSX 허용, 내용 기반 `checksum`으로 중복 업로드 방지. 업로드 메타 포함 가능. |
| GET | `/{companyId}` | `companyId` (path) | `CommonResponse<FileListResponse>` | **JWT** & companyId 가드 | **파일 목록 조회.** 회사별 업로드 이력과 각 항목 메타 반환. |
| DELETE | `/{companyId}/{fileId}` | path | `CommonResponse<Void>` | **JWT** & companyId 가드 | **파일 삭제.** 권한 및 소유 회사 검증 후 삭제. |
| GET | `/{companyId}/{fileId}/download` | path | `byte[]` (*raw*, headers 포함) | **JWT** & companyId 가드 | **파일 다운로드.** `Content-Disposition`/`ETag`/`Last-Modified` 헤더 세팅으로 캐시·무결성 지원. |

> **companyId 가드**: SecurityContext의 `JwtPrincipal.companyId`와 경로 `companyId` 일치 확인. 불일치 시 예외 발생.

---

## 7) PredictionController (`/api/prediction`)

| Method | Path | Req DTO/Params | Response | Auth/Headers | **기능** |
|---|---|---|---|---|---|
| GET | `/{companyId}` | `companyId` (path), `from`/`to` (query, Integer, 기본 0) | **`List<PredictionLoadResponse>` (*raw*)** | JWT 권장 | **연도 단위 예측값 + 실측값 결합 조회.** 요청 구간 내에서 서비스 `getYearlyWithActuals`로 병합된 결과를 반환. |

---

# 설계 초안 대비 차이/겹침 (요약)

- **파일 API 경로**: 설계는 `/api/file/{companyId}`(단수), 현재 코드는 `/api/files/{companyId}`(복수).
- **ML 예측 API**: 설계는 `/api/ml/{companyId}/prediction(s)`에 POST/GET/DELETE와 옵션(`includeActual`) 정의. 현재는 `/api/prediction/{companyId}` GET만 존재하고 *CommonResponse 미사용*.
- **협력사 가입 요청**: 설계 `/api/company/allow` ↔ 현재 `/api/company/signup/child` + `X-Company-Key`.
- **공통 응답 포맷**: 대부분 `CommonResponse<T>`, 단 `PredictionController`/파일 다운로드는 예외.

---

# 구현 우선순위 제안 (미구현/보완)

1) **Prediction API 정합화**
   - `POST /api/ml/{companyId}/prediction` (예측 저장)
   - `GET /api/ml/{companyId}/predictions` (옵션: `includeActual`, `metrics`, `from`, `to`)
   - `DELETE /api/ml/{companyId}/predictions` (정리)
   - 전부 `CommonResponse<T>`로 표준화.

2) **Data API 보완**
   - `PUT /api/data/{companyId}` (지표 값 수정)
   - `DELETE /api/data/{companyId}` (지표 값 삭제)

3) **파일 API 경로/스펙 통일**
   - 단/복수 경로 통일, Swagger에 허용 확장자/최대 용량/중복정책 명시.

4) **회사 트리 조회**
   - `/api/company/{companyId}/suppliers` (tier/상하위 필터 포함) 필요 시 추가.

5) **Swagger 보안 문서화**
   - SecuritySchemes(Bearer JWT) + `X-Company-Key` 헤더 파라미터 명시, 예시 요청/응답 샘플 제공.

