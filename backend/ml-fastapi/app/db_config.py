# db_config.py
import os
from sqlalchemy import create_engine
from dotenv import load_dotenv

load_dotenv()  # .env 읽기

def get_engine():
    user = os.getenv("MYSQL_USER", "esguser")
    pw   = os.getenv("MYSQL_PASSWORD", "esgpw")
    db   = os.getenv("MYSQL_DATABASE", "esgdb")
    host = os.getenv("MYSQL_HOST", "localhost")     # 도커 내부에서 호출 시 컨테이너명 예: esg_mariadb
    port = int(os.getenv("MARIADB_PORT", "3307"))   # 호스트 포트 기준. 컨테이너 내부면 3306

    url = f"mysql+pymysql://{user}:{pw}@{host}:{port}/{db}?charset=utf8mb4"
    return create_engine(url, pool_pre_ping=True)