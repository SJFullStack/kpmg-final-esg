## 1. IT 설계서 (기술 중심)

**목적:** ESG 자동화 플랫폼의 시스템 구조, 기술 흐름, 데이터베이스 및 배포 전략을 정의한다.

---

## 1. 시스템 아키텍처

- **전체 구조도:** React (Frontend) ↔ Spring Boot (Backend API) ↔ Python ML (분석 모듈) ↔ MariaDB (DB)  
- **서비스 간 통신 방식:** REST API (JSON 기반), 내부 호출  
- **인증/인가 흐름:** JWT 기반 토큰 인증, OAuth2 고려 가능  

---

## 2. 프론트엔드 설계

- **화면 흐름도:** [화면 흐름도](./프론트엔드_화면_흐름_최종.md)
- **컴포넌트 구조:** Card, Table, Chart, Upload, Login 등 모듈화  
- **상태 관리:** Context API (심플 구조), Redux 확장 가능  
- **API 연동:** Axios 기반 비동기 호출  

---

## 3. 백엔드 설계

- **구조:** Controller → Service → Repository (Spring Boot, JPA)  
- **주요 로직 흐름:**  
  - 업로드 파일 처리 → 데이터 추출 → DB 저장  
  - AI 모듈 호출 → ESG 점수 반환  
- **예외 처리 및 로깅:**  
  - Global Exception Handler  
  - Logback 기반 서버 로그 관리  

---

## 4. API 명세서

- **API 명세서:** [API 명세서](./API_명세서.md)
- **주요 API:**  
    - 파일 업로드/다운로드 API  
    - ESG 데이터 CRUD API  
    - ESG 점수 분석/예측 API  
    - 사용자/기업 관리 API  

---

## 5. 데이터베이스 설계

- **ERD:** Company, File, Data, Prediction, Code 테이블 중심  
- **테이블 정의서:**  
  - Company (id, name, industry, …)  
  - File (id, company_id, filename, …)  
  - Data (id, file_id, key, value, …)  
  - Prediction (id, company_id, score, year, …)  
  - Code (id, type, name, …)  

---

## 6. 머신러닝 모델 설계

- **호출 방식:** Flask API (Python)  
- **입력 구조:** 기업별 ESG 데이터 JSON  
- **출력 구조:** ESG 점수/트렌드 예측 JSON  
- **버전 관리:** 모델 버전 번호 관리 (v1, v2 …)  

---

## 7. 배포 및 인프라 설계

- **Dockerfile:** frontend, backend, db, ml 모듈 각각 컨테이너화  
- **Kubernetes:**  
  - Deployment, Service, Volume YAML 정의  
  - Pod 단위 실행 (frontend / backend / db / ml)  
- **배포 방식:** 초기 수동 배포 (Docker Compose), 차후 K8s 자동화  

---

## 8. 설계서 포함 문서

- ERD (DB 구조)
- 설계 다이어그램 (Drawio)
- 화면정의서 (UI/UX)  
- 기능정의서 (개발자 관점)  
- 아키텍처  

---
