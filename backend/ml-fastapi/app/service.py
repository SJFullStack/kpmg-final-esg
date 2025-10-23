"""
service.py
- 모델/피처 로딩 + 실제 예측 로직(백엔드 로직)의 집합
- 실제 학습된 모델 파일이 오면 '모델 예측'을 사용하고,
  아직 없으면 '백업(간단 추세) 예측'으로 서비스 연속성을 보장합니다.
"""

from __future__ import annotations
from pathlib import Path
from typing import Dict, Any, List, Tuple
import json
import numpy as np

try:
    import joblib  # 모델 파일(model.pkl) 로딩용
except Exception:
    joblib = None

APP_ROOT = Path(__file__).resolve().parent
MODELS_DIR = APP_ROOT / "models"

# --- 기본 메타/피처 정의(모델 파일이 없는 경우를 위한 안전장치) ---
FALLBACK_FEATURE_ORDER = [
    # 실제 학습 시 사용한 피처 이름/순서를 정의하세요.
    "scope1", "scope2", "scope3",
    "reduction_amount", "offset_amount",
    "sales_krw_100m", "debt_krw_100m",
]

_MODEL = None                # joblib로 로드한 파이프라인(있으면 사용)
_FEATURES: List[str] = []    # feature_names.json 또는 FALLBACK
_META: Dict[str, Any] = {"name": "FallbackRule", "version": "0.1.0"}


# ---------- 내부 유틸 ----------
def _resolve_latest_dir() -> Path | None:
    """
    models/latest.txt → "esg_forecast/1.0.0" 식의 상대경로를 읽어 최신 모델 폴더 결정.
    latest.txt가 없으면 models/<name>/<version>/ 패턴 중 사전역순 첫 폴더를 사용.
    """
    latest = MODELS_DIR / "latest.txt"
    if latest.exists():
        rel = latest.read_text().strip()
        p = MODELS_DIR / rel
        return p if p.exists() else None
    cands = sorted(MODELS_DIR.glob("*/*/*"), reverse=True)
    return cands[0] if cands else None


def _safe_float(x: Any, default: float = 0.0) -> float:
    try:
        return float(x)
    except Exception:
        return float(default)


# ---------- 아티팩트 로딩 ----------
def load_artifacts() -> Tuple[bool, str]:
    """
    model.pkl / feature_names.json / meta.json 로딩.
    - 성공: (True, "경로")
    - 실패: (False, "사유")  → 백업 예측 모드로 동작
    """
    global _MODEL, _FEATURES, _META

    d = _resolve_latest_dir()
    if not d:
        _FEATURES = FALLBACK_FEATURE_ORDER[:]
        _META = {"name": "FallbackRule", "version": "0.1.0"}
        return False, "No model directory. Fallback mode."

    feat = d / "feature_names.json"
    meta = d / "meta.json"
    model_pkl = d / "model.pkl"

    # feature order
    if feat.exists():
        try:
            _FEATURES = json.loads(feat.read_text())
        except Exception:
            _FEATURES = FALLBACK_FEATURE_ORDER[:]
    else:
        _FEATURES = FALLBACK_FEATURE_ORDER[:]

    # meta
    if meta.exists():
        try:
            _META = json.loads(meta.read_text())
        except Exception:
            _META = {"name": d.parent.name, "version": d.name}
    else:
        _META = {"name": d.parent.name, "version": d.name}

    # model
    if model_pkl.exists() and joblib is not None:
        try:
            _MODEL = joblib.load(model_pkl)
            return True, f"Loaded: {model_pkl}"
        except Exception as e:
            _MODEL = None
            _META = {"name": "FallbackRule", "version": "0.1.0"}
            return False, f"Failed to load model.pkl: {e}"

    _MODEL = None
    _META = {"name": "FallbackRule", "version": "0.1.0"}
    return False, f"No model.pkl under {d}. Fallback mode."


# ---------- 입력 정렬 ----------
def _build_X_row(features: Dict[str, Any]) -> np.ndarray:
    """
    요청 features(dict) → 학습 피처 순서(_FEATURES)대로 배열(1,n) 생성.
    누락 키가 있으면 KeyError를 던져 상위에서 400으로 반환하도록 합니다.
    """
    row, missing = [], []
    for name in _FEATURES:
        if name not in features:
            missing.append(name)
        else:
            row.append(_safe_float(features[name]))
    if missing:
        raise KeyError(f"Missing features: {missing} (required order: {_FEATURES})")
    return np.array(row, dtype=float).reshape(1, -1)


# ---------- 예측(핵심) ----------
def _fallback_trend(values: float) -> List[float]:
    """
    백업 규칙: 최근값을 기준으로 1%/1.5%/2% 증가(또는 감소) 등
    - 실제 운영 모델이 없을 때 UX 테스트/차트 렌더링을 위한 간단 규칙
    """
    v = float(values)
    return [max(0.0, v * 1.01), max(0.0, v * 1.015), max(0.0, v * 1.02)]


def predict_3y(features: Dict[str, Any]) -> Dict[str, List[float]]:
    """
    외부에서 호출되는 단일 진입점.
    반환: {"scope1":[y1,y2,y3], "scope2":[...], "scope3":[...]}
    """
    # 입력 검증/정렬(모델 예측용)
    X = None
    try:
        X = _build_X_row(features)
    except KeyError:
        # 모델이 없고 features 누락이 있어도, 백업 규칙은 최소 스코프3개만으로 동작하도록 허용
        pass

    out: Dict[str, List[float]] = {}
    scope_keys = ["scope1", "scope2", "scope3"]

    if _MODEL is not None and X is not None:
        # (권장) 멀티타깃 회귀: 예) predict → (1,3) × 3개년 형태라면
        # 실제 모델 형식에 맞게 아래를 조정하세요.
        # 여기서는 scope별로 3개년을 한 번에 주는 형태를 가정합니다.
        y = _MODEL.predict(X)  # 모델 출력 형태에 맞게 변환 필요
        # 예시: y가 (1, 9) 이고 [s1_y1,s1_y2,s1_y3, s2_y1,s2_y2,s2_y3, s3_y1,s3_y2,s3_y3]
        # 구조라면 아래처럼 분배:
        y = np.array(y).reshape(-1).tolist()
        if len(y) >= 9:
            out["scope1"] = [float(y[0]), float(y[1]), float(y[2])]
            out["scope2"] = [float(y[3]), float(y[4]), float(y[5])]
            out["scope3"] = [float(y[6]), float(y[7]), float(y[8])]
            return out
        # 그 외 형태면 모델 스펙에 맞게 매핑 로직 작성

    # --- 백업 규칙(모델 파일이 없거나 스펙이 불명확한 경우) ---
    for k in scope_keys:
        base = _safe_float(features.get(k, 0.0))
        out[k] = _fallback_trend(base)

    return out


def model_meta() -> Dict[str, Any]:
    """현재 모델/백업 규칙의 메타 정보(응답에 그대로 포함)"""
    return _META