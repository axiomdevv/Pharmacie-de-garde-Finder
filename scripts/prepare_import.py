"""Prepare the pharmacy directory for the Java import.

Reads  data/pharmacies_agadir_full.csv
Writes data/pharmacies_import.csv   (name, name_ar, address, phones, lat, lng)
Several phones are separated by ';'.
Run from the project root: python scripts/prepare_import.py
"""
import csv
import re
from pathlib import Path

SOURCE = Path("data/pharmacies_agadir_full.csv")
OUTPUT = Path("data/pharmacies_import.csv")
FIELDS = ["name", "name_ar", "address", "phones", "lat", "lng"]
# Rows left out by hand, besides the ones marked "Closed"
SKIPPED = {
    "105": "probable duplicate of Ennahda no. 104",
    "164": "Marjane Founty not found at this place",
    "211": "Propharma sells medical equipment",
}
# Google location code such as CC2M+47G, which is not a street address
LOCATION_CODE = re.compile(r"\(?\b[2-9CFGHJMPQRVWX]{4}\+[2-9CFGHJMPQRVWX]{2,3}\b\)?")


def normalise_phone(raw):
    """'+212 5 28 84 79 52' -> '0528847952'"""
    digits = re.sub(r"\D", "", raw)
    if digits.startswith("212"):
        digits = "0" + digits[3:]
    if not re.fullmatch(r"0[5-8]\d{8}", digits):
        raise ValueError(f"Unexpected phone number: {raw!r}")
    return digits


def main():
    with SOURCE.open(encoding="utf-8-sig", newline="") as file:
        rows = list(csv.DictReader(file))
    kept = [r for r in rows if r["status"] != "Closed" and r["no"] not in SKIPPED]

    # A number may belong to one pharmacy only: the one that has it as phone_1
    owner = {}
    for column in ["phone_1", "phone_2", "phone_3"]:
        for row in kept:
            if row[column]:
                phone = normalise_phone(row[column])
                first = owner.setdefault(phone, row["no"])
                if first != row["no"]:
                    print(f"  {phone} removed from {row['name']}: belongs to no. {first}")

    with OUTPUT.open("w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=FIELDS)
        writer.writeheader()
        for row in kept:
            writer.writerow({
                "name": row["name"],
                "name_ar": row["name_ar"],
                "address": LOCATION_CODE.sub("", row["address"]).strip(),
                "phones": ";".join(p for p, no in owner.items() if no == row["no"]),
                "lat": row["lat"],
                "lng": row["lng"],
            })
    print(f"{len(kept)} pharmacies written to {OUTPUT}, {len(rows) - len(kept)} left out")


if __name__ == "__main__":
    main()
