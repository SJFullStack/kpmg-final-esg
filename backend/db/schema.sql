/* ========================================================= */ -- 섹션 구분선
/* 공통 설정: InnoDB + utf8mb4                                 */ -- 스키마 공통 가정
/* MariaDB 10.5+ 기준 DATETIME DEFAULT/ON UPDATE 사용 가능      */ -- 버전 가정
/* ========================================================= */ -- 섹션 구분선

/* ========================================================= */ -- 코드 테이블 섹션 시작
/* [유지] code: 공통 코드 마스터 (변경 없음)                     */ -- METRIC에 scope1/2/3 코드(301/302/303) 필요
CREATE TABLE `code` ( -- [유지] 코드 마스터 테이블 생성
  `cd_id`   INT NOT NULL AUTO_INCREMENT COMMENT '코드 PK',
  `cd_group` ENUM('COMPANY_TIER','DATA_TYPE','METRIC','STATUS','INDUSTRY') NOT NULL
             COMMENT '코드 그룹(차수/데이터유형/지표/승인상태/산업분류)',
  `cd_code` INT NOT NULL COMMENT '그룹 내 코드 번호(예: 101,201,301,401,501…)',
  `cd_name` VARCHAR(255) NOT NULL COMMENT '표시명(예: 모회사, 탄소배출량, scope1, 승인요청, 전자)',
  PRIMARY KEY (`cd_id`),
  UNIQUE KEY `uk_code_group_code` (`cd_group`,`cd_code`),
  KEY `idx_code_group` (`cd_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='공통 코드 마스터(차수/데이터유형/지표/승인상태/산업분류)';

/* ========================================================= */ -- 회사 테이블 섹션 시작
/* [변경] company: 회사                                         */ 
CREATE TABLE `company` (
  `id`              INT NOT NULL AUTO_INCREMENT COMMENT '회사 ID',
  `name`            VARCHAR(255) NOT NULL COMMENT '회사명',
  `tier_cd_id`      INT NOT NULL COMMENT '코드: COMPANY_TIER(100번대)',
  `category_cd_id`  INT NOT NULL COMMENT '코드: INDUSTRY(200번대) - 예: 201 전기전자, 202 화학 …',
  `email`           VARCHAR(255) NOT NULL COMMENT '회사 대표 이메일',
  `department`      VARCHAR(255) DEFAULT NULL COMMENT '부서',
  `phone`           VARCHAR(20)  NOT NULL COMMENT '연락처',
  `aprv_cd`         VARCHAR(255) DEFAULT NULL COMMENT '본사 인증코드',
  `state_cd_id`     INT NOT NULL COMMENT '코드: STATUS(400번대)',
  `password`        VARCHAR(255) NOT NULL COMMENT '비밀번호 해시',
  `logo`            LONGBLOB     DEFAULT NULL COMMENT '회사 로고',
  `created_at`      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시',
  `updated_at`      DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시 자동갱신',
  `parent_id`       INT DEFAULT NULL COMMENT '상위(모) 회사 ID',
  `company_code`    VARCHAR(64) DEFAULT NULL COMMENT '회사 자체 유니크 코드',
  PRIMARY KEY (`id`),
  KEY `idx_company_name`   (`name`),
  KEY `idx_company_parent` (`parent_id`),
  KEY `idx_company_tier`   (`tier_cd_id`),
  KEY `idx_company_state`  (`state_cd_id`),
  KEY `idx_company_category` (`category_cd_id`),
  UNIQUE KEY `uk_company_company_code` (`company_code`),
  CONSTRAINT `fk_company_tier`
    FOREIGN KEY (`tier_cd_id`) REFERENCES `code` (`cd_id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_company_state`
    FOREIGN KEY (`state_cd_id`) REFERENCES `code` (`cd_id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_company_category`
    FOREIGN KEY (`category_cd_id`) REFERENCES `code` (`cd_id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_company_parent`
    FOREIGN KEY (`parent_id`)  REFERENCES `company` (`id`)
    ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='회사';

/* ========================================================= */ -- 파일 테이블 섹션 시작
/* [변경] file: 업로드 파일 (유형 코드 제거)                     */
CREATE TABLE `file` (
  `id`         BIGINT NOT NULL AUTO_INCREMENT COMMENT '파일 ID',
  `name`       VARCHAR(255) NOT NULL COMMENT '파일명',
  `mime_type`  VARCHAR(255) DEFAULT NULL COMMENT 'MIME 타입',
  `extension`  VARCHAR(10)  DEFAULT NULL COMMENT '확장자',
  `size`       BIGINT NOT NULL COMMENT '파일 크기',
  `checksum`   VARCHAR(64) NOT NULL COMMENT '내용 해시',
  `content`    MEDIUMBLOB DEFAULT NULL COMMENT '파일 바이너리',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '업로드일시',
  `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
  `company_id` INT NOT NULL COMMENT '소유 회사 ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_company_checksum` (`company_id`,`checksum`),
  KEY `idx_file_company` (`company_id`),
  CONSTRAINT `fk_file_company`
    FOREIGN KEY (`company_id`) REFERENCES `company` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `ck_file_checksum_format`
    CHECK (`checksum` REGEXP '^[0-9a-fA-F]{64}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='업로드 파일';

/* ========================================================= */ -- 데이터 테이블 섹션 시작
/* [유지] data: 연간 지표값 (scope1/2/3 포함 모든 지표를 행 단위로 저장) */
CREATE TABLE `data` ( -- [유지] 데이터 테이블
  `id`          BIGINT NOT NULL AUTO_INCREMENT COMMENT '데이터 ID',
  `type_cd_id`  INT NOT NULL COMMENT '코드: METRIC(300번대) - 301 scope1, 302 scope2, 303 scope3…',
  `value`       DECIMAL(25, 6) NOT NULL COMMENT '데이터 값',
  `year`        INT NOT NULL COMMENT '발생 연도(예: 2025)',
  `created_at`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시',
  `updated_at`  DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일시',
  `file_id`     BIGINT NOT NULL COMMENT '원천 파일 ID',
  PRIMARY KEY (`id`),
  KEY `idx_data_file`      (`file_id`),
  KEY `idx_data_type_year` (`type_cd_id`,`year`),
  CONSTRAINT `fk_data_file`
    FOREIGN KEY (`file_id`)    REFERENCES `file` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_data_type`
    FOREIGN KEY (`type_cd_id`) REFERENCES `code` (`cd_id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='업로드 데이터값';

/* ========================================================= */ -- 예측 테이블 섹션 시작
/* [변경] prediction: 단일 ESG 점수 → 지표별(SCOPE1/2/3) 시계열 예측 컬럼으로 교체 */
CREATE TABLE `prediction` ( -- [변경] 예측 테이블
  `id`             BIGINT NOT NULL AUTO_INCREMENT COMMENT '예측값 ID',
  `company_id`     INT NOT NULL COMMENT '회사 ID',
  /* ----- 여기부터 변경 ----- */
  `pred_scope1`    DECIMAL(25,6) DEFAULT NULL COMMENT '예측 Scope1',  -- [신규] scope1 값(없으면 NULL 허용)
  `pred_scope2`    DECIMAL(25,6) DEFAULT NULL COMMENT '예측 Scope2',  -- [신규] scope2 값
  `pred_scope3`    DECIMAL(25,6) DEFAULT NULL COMMENT '예측 Scope3',  -- [신규] scope3 값
  /* 단일 ESG 총점 컬럼(pred_esg_score)은 제거(더 이상 미사용)                           -- [삭제]
     ※ 실제 운영 DB에선 ALTER TABLE로 drop 하거나 남겨두고 미사용 처리 중 하나 선택 */
  `horizon`        ENUM('D','M','Q','Y') NOT NULL COMMENT '예측 시간단위', -- [유지]
  `pred_date`      DATETIME NOT NULL COMMENT '예측 기준 시각(대표일 규칙 적용)', -- [유지]
  `created_at`     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '기록 생성 시각', -- [유지]
  PRIMARY KEY (`id`),
  KEY `idx_prediction_company_date` (`company_id`,`horizon`,`pred_date`),
  /* 동일 시점의 중복을 막고 싶으면 아래 유니크를 활성화 */
  -- UNIQUE KEY `uk_prediction_unique_point` (`company_id`,`horizon`,`pred_date`),
  CONSTRAINT `fk_prediction_company`
    FOREIGN KEY (`company_id`) REFERENCES `company` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='지표별(SCOPE1/2/3) 예측 결과'; -- [변경] 주석 갱신

/* =========================================================
   그룹 일치 강제 트리거 (문자열 그룹 비교 + NULL 안전)
   -----------------------------------------------------------------
   목적:
     - company 테이블의 외래키 컬럼(tier_cd_id, state_cd_id, category_cd_id)이
       code 테이블의 올바른 그룹(COMPANY_TIER/STATUS/INDUSTRY)을 참조하도록 강제.
     - data 테이블의 type_cd_id가 code(METRIC) 그룹만 참조하도록 강제.
   배경:
     - code.cd_group 는 ENUM('COMPANY_TIER','DATA_TYPE','METRIC','STATUS','INDUSTRY')
       이므로 "숫자(100/200/300/400)"가 아니라 "문자열 그룹명"으로 비교해야 함.
     - 스칼라 서브쿼리 비교는 결과가 없을 때 NULL 이 나와 조건이 실행되지 않을 수 있어
       NOT EXISTS 패턴으로 "존재 + 그룹 일치"를 동시에 검증함.
   성능:
     - code.cd_id(PK), code.cd_group(보조 인덱스) 사용 → 매우 가볍게 동작.
   ========================================================= */

DROP TRIGGER IF EXISTS `trg_company_chk_group_bi`;
DROP TRIGGER IF EXISTS `trg_company_chk_group_bu`;
DROP TRIGGER IF EXISTS `trg_data_chk_group_bi`;
DROP TRIGGER IF EXISTS `trg_data_chk_group_bu`;

DELIMITER $$

/* =========================================================
   ① company 테이블 검증 트리거 (INSERT 전)
   이름: trg_company_chk_group_bi
   시점: BEFORE INSERT ON company
   목적:
     - 신규 회사 레코드가 입력될 때, 다음을 강제:
       1) NEW.tier_cd_id  → code(cd_group='COMPANY_TIER') 여야 함
       2) NEW.state_cd_id → code(cd_group='STATUS')        여야 함
       3) NEW.category_cd_id → code(cd_group='INDUSTRY')   여야 함
   동작:
     - 각 외래키 값이 code 에 "해당 그룹"으로 존재하는지 NOT EXISTS로 체크.
     - 위반 시 SIGNAL 로 명확한 메시지 반환(도메인 위배를 FK 위배보다 먼저 알려줌).
   주의:
     - FK 는 존재 유무만 강제하므로, "그룹 불일치"는 FK로 잡히지 않음 → 본 트리거가 필요.
   ========================================================= */
CREATE TRIGGER `trg_company_chk_group_bi`
BEFORE INSERT ON `company`
FOR EACH ROW
BEGIN
  /* 1) tier_cd_id: COMPANY_TIER 그룹 참조 필수 */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`tier_cd_id`
      AND cd_group = 'COMPANY_TIER'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.tier_cd_id must reference code(cd_group=COMPANY_TIER)';
  END IF;

  /* 2) state_cd_id: STATUS 그룹 참조 필수 (예: 승인대기/승인/반려 등) */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`state_cd_id`
      AND cd_group = 'STATUS'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.state_cd_id must reference code(cd_group=STATUS)';
  END IF;

  /* 3) category_cd_id: INDUSTRY 그룹 참조 필수 (업종 분류 코드) */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`category_cd_id`
      AND cd_group = 'INDUSTRY'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.category_cd_id must reference code(cd_group=INDUSTRY)';
  END IF;
END$$

/* =========================================================
   ② company 테이블 검증 트리거 (UPDATE 전)
   이름: trg_company_chk_group_bu
   시점: BEFORE UPDATE ON company
   목적:
     - 기존 회사 레코드의 코드 참조가 변경될 때도 일관성 유지.
     - INSERT 와 동일한 3가지 그룹 규칙을 UPDATE 시에도 강제.
   동작/주의:
     - 운영 중 코드 변경(특히 tier/state/category) 시 잘못된 그룹으로 바뀌지 않도록 방지.
   ========================================================= */
CREATE TRIGGER `trg_company_chk_group_bu`
BEFORE UPDATE ON `company`
FOR EACH ROW
BEGIN
  /* 1) tier_cd_id: COMPANY_TIER 그룹 유지 */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`tier_cd_id`
      AND cd_group = 'COMPANY_TIER'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.tier_cd_id must reference code(cd_group=COMPANY_TIER)';
  END IF;

  /* 2) state_cd_id: STATUS 그룹 유지 */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`state_cd_id`
      AND cd_group = 'STATUS'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.state_cd_id must reference code(cd_group=STATUS)';
  END IF;

  /* 3) category_cd_id: INDUSTRY 그룹 유지 */
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`category_cd_id`
      AND cd_group = 'INDUSTRY'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'company.category_cd_id must reference code(cd_group=INDUSTRY)';
  END IF;
END$$

/* =========================================================
   ③ data 테이블 검증 트리거 (INSERT 전)
   이름: trg_data_chk_group_bi
   시점: BEFORE INSERT ON data
   목적:
     - 지표 데이터(data.type_cd_id)가 반드시 code(METRIC) 그룹만 참조하도록 강제.
       (예: 301 scope1, 302 scope2, 303 scope3 …)
   동작:
     - NEW.type_cd_id 가 code 에 존재 & cd_group='METRIC' 인지 NOT EXISTS로 확인.
     - 위반 시 도메인 메시지로 즉시 차단.
   ========================================================= */
CREATE TRIGGER `trg_data_chk_group_bi`
BEFORE INSERT ON `data`
FOR EACH ROW
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`type_cd_id`
      AND cd_group = 'METRIC'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'data.type_cd_id must reference code(cd_group=METRIC)';
  END IF;
END$$

/* =========================================================
   ④ data 테이블 검증 트리거 (UPDATE 전)
   이름: trg_data_chk_group_bu
   시점: BEFORE UPDATE ON data
   목적:
     - 기존 데이터의 지표 코드가 변경될 때도 METRIC 그룹만 허용하도록 강제.
   동작/주의:
     - METRIC 이 아닌 그룹으로의 오표기를 사전에 방지.
   ========================================================= */
CREATE TRIGGER `trg_data_chk_group_bu`
BEFORE UPDATE ON `data`
FOR EACH ROW
BEGIN
  IF NOT EXISTS (
    SELECT 1
    FROM `code`
    WHERE cd_id = NEW.`type_cd_id`
      AND cd_group = 'METRIC'
  ) THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'data.type_cd_id must reference code(cd_group=METRIC)';
  END IF;
END$$

DELIMITER ;



