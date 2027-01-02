"""Clean the OpenStreetMap download into a pharmacy directory.

Reads  data/osm_pharmacies_agadir.csv
Writes data/pharmacies_agadir.csv   rows ready to import
       data/pharmacies_review.csv   rows a human must check, with the reason
Run from the project root: python scripts/clean_pharmacies.py
"""
import csv
import re
from pathlib import Path

SOURCE = Path("data/osm_pharmacies_agadir.csv")
CLEAN = Path("data/pharmacies_agadir.csv")
REVIEW = Path("data/pharmacies_review.csv")
FIELDS = ["name", "name_ar", "address", "phone", "lat", "lng"]
ARABIC = re.compile(r"[\u0600-\u06FF]")


def split_languages(text):
    """'Pharmacie Adam صيدلية ادم' -> ('Pharmacie Adam', 'صيدلية ادم')"""
    match = ARABIC.search(text)
    if not match:
        return text.strip(), ""
    latin = re.sub(r"\s+et$", "", text[:match.start()].strip())
    return latin, text[match.start():].strip()


def clean(row):
    name, arabic = split_languages(row["name"])
    arabic = row["name_ar"] or arabic
    if arabic == "صيدلية":  # just the word "pharmacy", not a name
        arabic = ""
    address, _ = split_languages(row["address"])
    return {**row, "name": name, "name_ar": arabic, "address": address}


def problem(row):
    if not row["name"]:
        return "no French name"
    if not re.search(r"pharmac", row["name"], re.IGNORECASE):
        return "maybe not a pharmacy"
    return ""


def write(path, fields, rows):
    with path.open("w", newline="", encoding="utf-8-sig") as file:
        writer = csv.DictWriter(file, fieldnames=fields)
        writer.writeheader()
        writer.writerows(rows)


def main():
    with SOURCE.open(encoding="utf-8-sig", newline="") as file:
        rows = [clean(row) for row in csv.DictReader(file)]
    ready = [r for r in rows if not problem(r)]
    review = [{**r, "reason": problem(r)} for r in rows if problem(r)]
    write(CLEAN, FIELDS, ready)
    write(REVIEW, FIELDS + ["reason"], review)
    print(f"{len(ready)} ready, {len(review)} to review")
    for field in ["name_ar", "address", "phone"]:
        print(f"  missing {field}: {sum(not r[field] for r in ready)}")


if __name__ == "__main__":
    main()
