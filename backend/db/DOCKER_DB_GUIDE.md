---

# ESG 프로젝트 DB 실행 가이드

이 문서는 **프로젝트 DB 환경(MariaDB + Adminer)** 을 Docker로 실행하는 방법을 설명합니다.
아래 순서를 차례대로 따라 하시면 됩니다.

---

## 0. Docker 실행   

Docker 앱을 먼저 실행해주세요

---
## 1. 필요한 파일 확인

레포지토리에서 다음 파일들이 있는지 확인하세요:

* `docker-compose.yml`
* `.env.example`
* `schema.sql`
* `seed.sql`

---

## 2. `.env` 파일 만들기

`.env.example` 파일을 복사해서 `.env` 파일을 만들어 주세요.

```bash
cp .env.example .env
```

그리고 `.env` 파일을 열어서 DB 계정/비밀번호를 설정합니다.

예시:

```env
MYSQL_ROOT_PASSWORD=changeme
MYSQL_DATABASE=teamdb
MYSQL_USER=teamuser
MYSQL_PASSWORD=changeme
```

> ⚠️ `.env` 파일은 개인 설정 파일이라 깃허브에 올라가지 않습니다. 꼭 각자 만들어야 합니다.

---

## 3. Docker 실행

루트 경로(프로젝트 최상단)에서 다음 명령어를 실행하세요:

```bash
docker compose up -d
```

* `-d` : 백그라운드 실행
* 첫 실행 시 자동으로 MariaDB와 Adminer 이미지를 다운로드합니다.

---

## 4. 실행 상태 확인

현재 실행 중인 컨테이너를 확인하려면:

```bash
docker ps
```

정상 실행 시 예시:

```
CONTAINER ID   IMAGE            STATUS          PORTS
xxxxxx         mariadb:10.11    Up (healthy)    0.0.0.0:3307->3306/tcp
yyyyyy         adminer:latest   Up              0.0.0.0:8081->8080/tcp
```

---

## 5. Adminer 접속

브라우저에서 다음 주소를 엽니다:

```
http://localhost:8081
```

로그인 정보:

* 서버: `esg_mariadb` (또는 `localhost`)
* 사용자: `.env`에 적은 `MYSQL_USER`
* 비밀번호: `.env`에 적은 `MYSQL_PASSWORD`
* 데이터베이스: `.env`에 적은 `MYSQL_DATABASE`

---

## 6. DB 초기화 (테이블/기본 데이터)

1. MariaDB 컨테이너에 접속합니다.

   ```bash
   docker exec -it esg_mariadb bash
   ```

2. 컨테이너 안에서 `schema.sql`과 `seed.sql`을 실행합니다.

   ```bash
   mysql -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < /docker-entrypoint-initdb.d/schema.sql
   mysql -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < /docker-entrypoint-initdb.d/seed.sql
   ```

---

## 7. 컨테이너 중지 / 다시 실행

* **중지 (데이터 유지됨)**

  ```bash
  docker compose stop
  ```
* **다시 실행**

  ```bash
  docker compose start
  ```
* **완전 종료 + 데이터 삭제 (⚠️ 주의)**

  ```bash
  docker compose down -v
  ```

---

## 8. 자주 쓰는 명령어 요약

| 동작               | 명령어                                                  |
| ---------------- | ---------------------------------------------------- |
| 컨테이너 실행          | `docker compose up -d`                               |
| 실행 상태 확인         | `docker ps`                                          |
| 컨테이너 중지          | `docker compose stop`                                |
| 컨테이너 재시작         | `docker compose start`                               |
| 컨테이너 삭제 + 데이터 삭제 | `docker compose down -v`                             |
| DB 직접 접속         | `docker exec -it esg_mariadb mysql -u$MYSQL_USER -p` |

---
