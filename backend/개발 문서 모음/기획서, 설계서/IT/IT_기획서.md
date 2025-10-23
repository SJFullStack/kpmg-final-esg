## 1. IT 기술 기획서

**목적:** ESG 데이터 자동화 플랫폼의 기술적 기반과 개발 방향을 명확히 정의하고, 팀 내 역할 및 일정 관리의 기준을 마련한다.

---

## 1. 프로젝트 개요

- **프로젝트 명:** ESG 자동화 플랫폼 (ESG Automation Platform)
- **개발 목적 및 배경:**  
  - ESG 공시 및 보고 요구가 강화됨에 따라, 기업 데이터의 자동 수집·분석·보고가 필요  
  - 기존 수작업 기반 ESG 보고의 비효율성 해결  
  - AI 기반 분석과 시각화 대시보드를 통해, 기업이 쉽게 ESG 성과를 관리할 수 있는 플랫폼 구축
- **주요 기능 요약:**  
  - ESG 데이터 업로드 (CSV/Excel) 및 자동 분류  
  - AI 기반 ESG 점수 예측 및 트렌드 분석  
  - 기업별 ESG 리포트 조회  
  - 관리자 페이지에서 기업 정보 CRUD 관리  
  - 대시보드 시각화 (차트, 그래프, 카드 UI)

---

## 2. 기술 스택

- **프론트엔드:** React, Html, CSS, TypeScript
- **백엔드:** Spring Boot, JWT, REST API, JPA
- **머신러닝:** Python, Pandas, TensorFlow (PyTorch)  
- **데이터베이스:** MariaDB
- **인프라:** Linux, Docker, Kubernetes  

---

## 3. 시스템 아키텍처

**아키텍처 다이어그램**

![프로젝트 아키텍쳐(.md)](./아키텍쳐.md)
![프로젝트 아키텍쳐(초안)](./images/Architecture_draft.jpg)

---

## 4. API 설계 개요

- **주요 엔드포인트 (예시):**
  - `POST /api/auth/login` → 사용자 로그인
  - `POST /api/company` → 기업 등록
  - `PUT /api/company/{id}` → 기업 수정
  - `DELETE /api/company/{id}` → 기업 삭제
  - `POST /api/file/upload` → ESG 데이터 파일 업로드
  - `GET /api/prediction/{companyId}` → AI 예측 결과 조회  

- **요청/응답 구조:**  
  - JSON 기반 Request & Response  
  - 표준화된 응답 구조 (status, message, data)  

- **에러 처리 방식:**  
  - HTTP Status Code 기반 (200 OK, 400 Bad Request, 401 Unauthorized, 500 Internal Server Error 등)  
  - 에러 메시지 JSON 통일  

---

## 5. 개발 일정 및 WBS

- **1단계: 설계 (8월 11일 ~ 8월 14일)**  
  - ERD 작성, 아키텍처 다이어그램, 기능 정의서  
- **2단계: 개발 (8월 18일 ~ 8월 21일)**  
  - 백엔드 API 개발 (Spring Boot)  
  - 프론트엔드 React 컴포넌트 개발  
  - DB 스키마 설계 및 구축
  - 머신러닝 모델 설계 및 시각화 연결
- **3단계: 통합 및 테스트 (8월 22일)**  
  - 단위/통합 테스트  
  - ML 모듈 연동  
- **4단계: 배포 (8월 25일 ~ 8월 26일)**  
  - Docker 기반 컨테이너 배포  
  - Kubernetes 환경 구성  

- **역할 분담:**  
  - **팀장(황선재):** 프로젝트 관리 및 머신러닝 
  - **프론트엔드 담당(김한재, 전유리):** React UI/UX 개발  
  - **백엔드 담당(김태영, 조이슬):** Spring Boot API, DB 연동  
  - **머신러닝 담당(김은애, 하준석, 황선재):** 데이터 분석 및 예측 모델 개발  
  - **기타(황선재 외):** 문서 작성, 발표 준비  

---

## 6. 배포 전략

- **Docker 컨테이너 구성:**  
  - `frontend` (React)  
  - `backend` (Spring Boot)  
  - `db` (MariaDB)  
  - `ml` (Logistic Regression, LightGBM 모델 서버)  

- **Kubernetes 클러스터 구조:**  
  - Pod 단위 배포 (frontend, backend, db, ml)  
  - Load Balancer를 통한 트래픽 분산  

- **배포 방식:**  
  - 초기: 수동 배포 (Docker Compose)  
  - 차후: Kubernetes 자동 배포 고려  

---

## 7. 테스트 및 품질 관리

- **테스트 계획:**  
  - 단위 테스트: JUnit (백엔드), Jest (프론트엔드)  
  - 통합 테스트: API 통신 및 DB 검증  
  - 사용자 테스트: 파일 업로드 → 분석 결과 대시보드 검증  

- **품질 관리:**  
  - GitHub PR 코드 리뷰  
  - ESLint (프론트엔드), Checkstyle (백엔드)  
  - 지속적 통합(CI) 적용 (GitHub Actions)  

---
