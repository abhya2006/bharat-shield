from random import choice, randint, random

from app.schemas import SyntheticFraudResponse


def generate_synthetic_transactions(count: int) -> SyntheticFraudResponse:
    transactions = []
    for idx in range(max(1, min(count, 200))):
        fraud = random() > 0.45
        transactions.append({
            "userId": f"U{randint(1, 9):03d}",
            "amount": randint(20000, 120000) if fraud else randint(100, 5000),
            "beneficiaryId": choice(["MULE900", "B999", "SCAM777"]) if fraud else f"B{randint(100, 400)}",
            "deviceId": choice(["D-MULE-01", "ROOT-DEVICE", "BOT-EMU-7"]) if fraud else f"D{randint(100, 400)}",
            "ipAddress": choice(["185.10.1.4", "103.99.4.1", "45.88.2.1"]) if fraud else "49.36.1.10",
            "location": choice(["Unknown", "VPN", "Offshore"]) if fraud else choice(["Delhi", "Mumbai", "Bengaluru"]),
            "paymentMode": "UPI",
            "label": "FRAUD" if fraud else "SAFE",
        })
    return SyntheticFraudResponse(count=len(transactions), transactions=transactions)
