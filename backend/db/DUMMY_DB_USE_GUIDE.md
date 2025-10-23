좋습니다 👍 여기 그대로 복붙해서 쓰시면 돼요:

---

# DB 세팅 가이드

팀 공통 MariaDB 환경에서 동일한 더미데이터를 사용하기 위해 작성된 가이드입니다.
모든 팀원은 아래 순서대로 실행하여 DB를 세팅해주세요.

---

## 1. Docker 컨테이너 기동

```bash
docker compose up -d
```

---

## 2. 스키마 생성

DB 구조(schema)를 생성합니다.

```bash
docker exec -i esg_mariadb \
  mysql -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE \
  < db/schema.sql
```

---

## 3. 더미데이터 주입

프로젝트 공통 더미데이터(`team_dummy_dump.sql`)를 DB에 주입합니다.

```bash
docker exec -i esg_mariadb \
  mysql -u$MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE \
  < db/team_dummy_dump.sql
```

---

## 4. 확인

Adminer 또는 터미널에서 데이터가 잘 들어갔는지 확인하세요.

```sql
SELECT COUNT(*) FROM company;
SELECT COUNT(*) FROM data;
```

---

## 참고

* `team_dummy_dump.sql` : 공통 더미데이터 (백엔드/프론트 개발용)
* 추후 머신러닝 팀에서 만든 대규모 데이터는 `ml_seed.sql` 로 별도 공유 예정

---