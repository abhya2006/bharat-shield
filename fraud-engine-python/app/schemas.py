from decimal import Decimal
from typing import Dict, List, Optional

from pydantic import BaseModel, Field


class FraudPredictionRequest(BaseModel):
    userId: str
    beneficiaryId: str
    deviceId: str
    ipAddress: Optional[str] = None
    location: Optional[str] = None
    paymentMode: Optional[str] = "UPI"
    amount: Decimal = Field(gt=0)
    transactionCountLast10Min: Optional[int] = 0
    userDailyTotal: Optional[Decimal] = None
    deviceAgeDays: Optional[int] = None
    beneficiaryAgeDays: Optional[int] = None
    simSwapRecent: Optional[bool] = False
    payeeRiskTier: Optional[str] = "STANDARD"


class FraudPredictionResponse(BaseModel):
    riskScore: float
    riskLevel: str
    decision: str
    reasons: List[str]
    modelVersion: str = "risk-fusion-v1"
    components: Dict[str, float] = Field(default_factory=dict)


class HumoBotRequest(BaseModel):
    userId: str
    message: str
    beneficiaryId: Optional[str] = None
    upiId: Optional[str] = None
    url: Optional[str] = None
    callDescription: Optional[str] = None
    screenshotBase64: Optional[str] = None


class HumoBotResponse(BaseModel):
    scamScore: float
    decision: str
    warnings: List[str]
    recommendedAction: str = "VERIFY"


class SyntheticFraudResponse(BaseModel):
    count: int
    transactions: List[dict]


class FederatedUpdateRequest(BaseModel):
    bankId: str
    modelVersion: str
    encryptedGradientSummary: Dict[str, float]
    sampleCount: Optional[int] = None
    suspiciousBeneficiaries: List[str] = Field(default_factory=list)
    suspiciousDevices: List[str] = Field(default_factory=list)
    suspiciousIpPrefixes: List[str] = Field(default_factory=list)


class FederatedUpdateResponse(BaseModel):
    status: str
    aggregationRound: str
    message: str
    propagatedEntities: List[str] = Field(default_factory=list)
