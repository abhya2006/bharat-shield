import os

from app.schemas import FraudPredictionRequest

try:
    from neo4j import GraphDatabase
except ImportError:
    GraphDatabase = None


BENEFICIARY_IN_DEGREE = {
    "MULE900": 18,
    "B999": 11,
    "SCAM777": 25,
}
SHARED_DEVICES = {
    "D-MULE-01": 9,
    "ROOT-DEVICE": 6,
}


def _neo4j_driver():
    if GraphDatabase is None:
        return None
    uri = os.getenv("NEO4J_URI")
    username = os.getenv("NEO4J_USERNAME", "neo4j")
    password = os.getenv("NEO4J_PASSWORD", "bharatshield123")
    if not uri:
        return None
    try:
        return GraphDatabase.driver(uri, auth=(username, password))
    except Exception:
        return None


def _neo4j_score(request: FraudPredictionRequest) -> tuple[float, list[str]] | None:
    driver = _neo4j_driver()
    if driver is None:
        return None
    query = """
    MERGE (u:User {userId: $userId})
    MERGE (b:Beneficiary {beneficiaryId: $beneficiaryId})
    MERGE (d:Device {deviceId: $deviceId})
    MERGE (u)-[:PAID_TO]->(b)
    MERGE (u)-[:USES_DEVICE]->(d)
    WITH b, d
    OPTIONAL MATCH (other:User)-[:PAID_TO]->(b)
    WITH b, d, count(DISTINCT other) AS incomingUsers
    OPTIONAL MATCH (shared:User)-[:USES_DEVICE]->(d)
    RETURN incomingUsers, count(DISTINCT shared) AS sharedUsers
    """
    try:
        with driver.session() as session:
            record = session.run(
                query,
                userId=request.userId,
                beneficiaryId=request.beneficiaryId,
                deviceId=request.deviceId,
            ).single()
        if not record:
            return 0.0, []
        incoming_users = record["incomingUsers"] or 0
        shared_users = record["sharedUsers"] or 0
        score = 0.0
        reasons: list[str] = []
        if incoming_users >= 10:
            score += 0.22
            reasons.append("Neo4j graph shows beneficiary is paid by many unrelated users")
        if shared_users >= 5:
            score += 0.18
            reasons.append("Neo4j graph shows device shared across multiple users")
        return min(score, 0.35), reasons
    except Exception:
        return None
    finally:
        driver.close()


def graph_score(request: FraudPredictionRequest) -> tuple[float, list[str]]:
    live_score = _neo4j_score(request)
    if live_score is not None and live_score[1]:
        return live_score

    score = 0.0
    reasons: list[str] = []

    incoming_users = BENEFICIARY_IN_DEGREE.get(request.beneficiaryId, 0)
    if incoming_users >= 10:
        score += 0.22
        reasons.append("Beneficiary receives funds from many unrelated users")

    shared_users = SHARED_DEVICES.get(request.deviceId, 0)
    if shared_users >= 5:
        score += 0.18
        reasons.append("Device is shared across multiple accounts")

    return min(score, 0.35), reasons
