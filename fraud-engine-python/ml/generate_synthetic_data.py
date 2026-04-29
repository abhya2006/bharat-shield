import csv
from pathlib import Path

from app.fraud_twin_engine import generate_synthetic_transactions


def main():
    output = Path(__file__).resolve().parents[1] / "data" / "synthetic_transactions.csv"
    data = generate_synthetic_transactions(500).transactions
    with output.open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=data[0].keys())
        writer.writeheader()
        writer.writerows(data)
    print(f"Generated {len(data)} synthetic transactions at {output}")


if __name__ == "__main__":
    main()
