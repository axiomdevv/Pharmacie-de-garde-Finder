"""Download Agadir pharmacies from OpenStreetMap into data/osm_pharmacies_agadir.csv.

Data (c) OpenStreetMap contributors, ODbL licence: credit them in the app.
Uses only the standard library. Run from the project root:
    python scripts/fetch_osm_pharmacies.py
"""
import csv
import json
import re
import ssl
import urllib.parse
import urllib.request
from pathlib import Path

OVERPASS_URL = "https://overpass-api.de/api/interpreter"
# south, west, north, east: a rectangle around Agadir
BBOX = "30.38,-9.65,30.47,-9.48"
QUERY = f'[out:json][timeout:60];nwr["amenity"="pharmacy"]({BBOX});out center;'
# Some Python installs on Windows (MSYS2) have no list of trusted certificate
# authorities. Git for Windows ships one, so we add it when it exists.
GIT_CA_BUNDLE = Path(r"C:\Program Files\Git\mingw64\etc\ssl\certs\ca-bundle.crt")
OUTPUT = Path("data/osm_pharmacies_agadir.csv")
FIELDS = ["name", "name_ar", "address", "phone", "lat", "lng"]


def normalise_phone(raw):
    """'+212 5 28 22 88 94' -> '0528228894'. Returns '' if it isn't a Moroccan number."""
    first = (raw or "").split(";")[0]
    digits = re.sub(r"\D", "", first)
    if digits.startswith("00212"):
        digits = digits[5:]
    elif digits.startswith("212"):
        digits = digits[3:]
    if len(digits) == 9:
        digits = "0" + digits
    return digits if len(digits) == 10 and digits.startswith("0") else ""


def trusted_context():
    context = ssl.create_default_context()  # certificate checking stays ON
    if GIT_CA_BUNDLE.is_file():
        context.load_verify_locations(cafile=str(GIT_CA_BUNDLE))
    return context


def to_row(element):
    tags = element.get("tags", {})
    # points have lat/lon directly, buildings have them under "center"
    position = element if "lat" in element else element["center"]
    address = " ".join(filter(None, [tags.get("addr:housenumber"), tags.get("addr:street")]))
    return {
        "name": tags.get("name:fr") or tags.get("name", ""),
        "name_ar": tags.get("name:ar", ""),
        "address": address,
        "phone": normalise_phone(tags.get("phone") or tags.get("contact:phone")),
        "lat": position["lat"],
        "lng": position["lon"],
    }


def main():
    body = urllib.parse.urlencode({"data": QUERY}).encode()
    request = urllib.request.Request(
        OVERPASS_URL, data=body,
        headers={"User-Agent": "PharmacieDeGardeFinder/0.1 (student project)"})
    with urllib.request.urlopen(request, timeout=90, context=trusted_context()) as response:
        elements = json.load(response)["elements"]

    rows = sorted((to_row(e) for e in elements), key=lambda r: r["name"])
    OUTPUT.parent.mkdir(exist_ok=True)
    # utf-8-sig so that Excel shows Arabic correctly
    with OUTPUT.open("w", newline="", encoding="utf-8-sig") as file:
        writer = csv.DictWriter(file, fieldnames=FIELDS)
        writer.writeheader()
        writer.writerows(rows)

    print(f"{len(rows)} pharmacies written to {OUTPUT}")
    for field in ["name", "name_ar", "address", "phone"]:
        print(f"  missing {field}: {sum(not r[field] for r in rows)}")


if __name__ == "__main__":
    main()
