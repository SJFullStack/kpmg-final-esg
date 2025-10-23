"""
schemas.py
- FastAPI 요청/응답 모델 정의 (프론트/백 모두 참고용)
- 우리 서비스는 ESG 점수를 예측하지 않고, scope1/2/3의 3개년 예측만 제공합니다.
"""

from __future__ import annotations
from typing import Dict, Any, List, Optional
from pydantic import BaseModel, Field


class Predict3YRequest(BaseModel):
    """
    프론트 → (백엔드) → ML FastAPI 로 들어오는 요청 본문
    - company_id: 어느 회사를 대상으로 예측하는지
    - start_year: 예측 시작 연도. None이면 서버가 '올해+1'로 자동 계산
    - features: 학습에 사용했던 입력 피처 집합(키 이름은 학습/사전 정의와 동일해야 함)
    """
    company_id: int
    start_year: Optional[int] = Field(
        None, description="예측 시작 연도(예: 2025). 지정 안 하면 서버가 자동 계산"
    )
    features: Dict[str, Any]


class YearValue(BaseModel):
    """연도-값 한 점(차트/테이블 렌더링에 그대로 사용 가능)"""
    year: int
    value: float


class Predict3YResponse(BaseModel):
    """
    응답 본문
    - forecasts: scope1/2/3 각각 리스트로 3년치 제공
      예) {"scope1":[{year:2025,value:...},...], "scope2":[...], "scope3":[...]}
    - model: 현재 사용 중인 모델(또는 백업 규칙) 메타 정보
    """
    company_id: int
    horizon: List[int] = [1, 2, 3]  # 1~3년
    forecasts: Dict[str, List[YearValue]]
    model: Dict[str, Any]