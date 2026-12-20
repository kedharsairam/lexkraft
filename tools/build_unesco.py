#!/usr/bin/env python3
"""Build the bundled UNESCO World Heritage dataset.

Source of truth: the UNESCO World Heritage Centre official list XML
(https://whc.unesco.org/en/list/xml/). One download, every site on
Earth. German display names and one-line notes for 34 German-speaking
sites are curated in CURATED below, keyed by the official English
name; the build fails loudly if a key stops matching.

Usage:
    python3 tools/build_unesco.py [--xml PATH] [--out PATH]

Without --xml the XML is downloaded fresh. Output defaults to
app/src/main/assets/data/unesco.json.
"""

import argparse
import html
import json
import pathlib
import re
import sys
import urllib.request
import xml.etree.ElementTree as ET

XML_URL = "https://whc.unesco.org/en/list/xml/"
USER_AGENT = (
    "LexKraft/0.1 (offline education app; "
    "https://github.com/kedharsairam/lexkraft)"
)
REPO_ROOT = pathlib.Path(__file__).resolve().parent.parent
DEFAULT_OUT = REPO_ROOT / "app/src/main/assets/data/unesco.json"

# Curated German names + one-line notes, keyed by official site name.
# (official name) -> (German name, note)
CURATED = {
    "Aachen Cathedral": ("Aachener Dom", "Charlemagnes cathedral, one of the first sites ever listed."),
    "Cologne Cathedral": ("Kölner Dom", "Gothic cathedral begun in 1248, finished only in 1880."),
    "Hanseatic City of Lübeck": ("Historische Altstadt von Lübeck", "Hanseatic trading city of brick Gothic halls."),
    "Town Hall and Roland on the Marketplace of Bremen": ("Rathaus und Roland von Bremen", "Medieval town hall with its famous stone guardian."),
    "Old town of Regensburg with Stadtamhof": ("Altstadt von Regensburg", "Two thousand years on one bend of the Danube."),
    "Palaces and Parks of Potsdam and Berlin": ("Schlösser und Parks von Potsdam und Berlin", "Sanssouci and the Prussian palace landscape."),
    "Classical Weimar": ("Klassisches Weimar", "Goethe and Schiller wrote here. The town remembers."),
    "Speyer Cathedral": ("Speyerer Dom", "The largest Romanesque cathedral in Europe."),
    "Roman Monuments, Cathedral of St Peter and Church of Our Lady in Trier": ("Römische Denkmäler in Trier", "Porta Nigra and Roman baths on the Moselle."),
    "Würzburg Residence with the Court Gardens and Residence Square": ("Würzburger Residenz", "Prince-bishops palace with Tiepolo ceiling frescoes."),
    "Town of Bamberg": ("Altstadt von Bamberg", "A town of seven hills, unharmed since the Middle Ages."),
    "Mines of Rammelsberg, Historic Town of Goslar and Upper Harz Water Management System": ("Historische Altstadt Goslar", "Timber-framed streets beneath the Rammelsberg mine."),
    "Collegiate Church, Castle and Old Town of Quedlinburg": ("Altstadt von Quedlinburg", "Over a thousand half-timbered houses in one old town."),
    "Historic Centres of Stralsund and Wismar": ("Historische Zentren von Stralsund und Wismar", "Brick Gothic port towns on the Baltic."),
    "Speicherstadt and Kontorhaus District with Chilehaus": ("Speicherstadt und Kontorhäuser", "Red-brick warehouse city on the canals."),
    "Water Management System of Augsburg": ("Augsburg", "Two thousand years from Roman camp to modern city."),
    "Wartburg Castle": ("Wartburg bei Eisenach", "Luther translated the New Testament hidden in this castle."),
    "Upper Middle Rhine Valley": ("Oberes Mittelrheintal", "Castles and vineyards along sixty kilometres of Rhine."),
    "Historic Centre of Vienna": ("Historisches Zentrum von Wien", "Imperial capital of music, coffee houses and ring boulevards."),
    "Palace and Gardens of Schönbrunn": ("Schönbrunn", "The Habsburg summer palace and its great park."),
    "Historic Centre of the City of Salzburg": ("Historische Stadt Salzburg", "Mozart birthplace in a baroque old town."),
    "City of Graz – Historic Centre and Schloss Eggenberg": ("Altstadt von Graz", "Renaissance courtyards under the Schlossberg."),
    "Wachau Cultural Landscape": ("Kulturlandschaft Wachau", "Danube valley of vineyards and monastery towns."),
    "Hallstatt-Dachstein / Salzkammergut Cultural Landscape": ("Hallstatt-Dachstein", "Salt, lake and mountain in one postcard village."),
    "Semmering Railway": ("Semmeringbahn", "The first mountain railway in Europe, still running."),
    "The Great Spa Towns of Europe": ("Baden bei Wien", "Biedermeier spa town of the great European spas."),
    "Old City of Berne": ("Altstadt von Bern", "Sandstone arcades and bear pits in the capital."),
    "Abbey of St Gall": ("Stift St. Gallen", "Baroque abbey library in rococo wood and gold."),
    "Three Castles, Defensive Wall and Ramparts of the Market-Town of Bellinzona": ("Drei Burgen von Bellinzona", "Medieval castles guarding the Alpine passes."),
    "Lavaux, Vineyard Terraces": ("Lavaux Weinberge", "Terraced vineyards above Lake Geneva."),
    "Swiss Alps Jungfrau-Aletsch": ("Jungfrau-Aletsch", "The great glacier country of the high Alps."),
    "Rhaetian Railway in the Albula / Bernina Landscapes": ("Rhätische Bahn", "Glacier Express country: bridges, tunnels, panoramas."),
    "Monte San Giorgio": ("Monte San Giorgio", "Fossil mountain above an Italian-speaking lake."),
    "La Chaux-de-Fonds / Le Locle, Watchmaking Town Planning": ("La Chaux-de-Fonds / Le Locle", "Watchmaking towns built like factories of time."),
}


def clean_text(raw: str) -> str:
    text = re.sub(r"<[^>]+>", " ", raw or "")
    text = html.unescape(text)
    text = text.replace("\u2013", "-").replace("\u2014", "-")
    return re.sub(r"\s+", " ", text).strip()


def clean_name(raw: str) -> str:
    # Shipped text carries no em/en dashes; official titles that use
    # them are normalised to a plain hyphen.
    text = raw.replace("\u2013", "-").replace("\u2014", "-")
    return re.sub(r"\s+", " ", text).strip()


def short_note(raw_html: str, limit: int = 200) -> str:
    text = clean_text(raw_html)
    if len(text) <= limit:
        return text
    cut = text.rfind(". ", 0, limit)
    if cut > limit // 2:
        return text[: cut + 1]
    return text[:limit].rsplit(" ", 1)[0].rstrip(",;:") + "."


def fetch_xml(path_arg):
    if path_arg:
        return pathlib.Path(path_arg).read_bytes()
    req = urllib.request.Request(XML_URL, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=90) as resp:  # noqa: S310 (official UNESCO endpoint)
        return resp.read()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--xml", help="Use a cached UNESCO XML file instead of downloading")
    parser.add_argument("--out", default=str(DEFAULT_OUT), help="Output JSON path")
    args = parser.parse_args()

    root = ET.fromstring(fetch_xml(args.xml))
    curated_lookup = {clean_name(k): v for k, v in CURATED.items()}
    sites = []
    matched_curated = set()
    for row in root.findall("row"):
        fields = {child.tag: (child.text or "").strip() for child in row}
        name = clean_name(fields.get("site", ""))
        if not name:
            continue
        countries = [c.strip() for c in fields.get("states", "").split(",") if c.strip()]
        codes = [c.strip().upper() for c in fields.get("iso_code", "").split(",") if c.strip()]
        region = clean_text(fields.get("regions", "")).split(",")[0].strip()
        german_name, curated_note = curated_lookup.get(name, ("", ""))
        if german_name:
            matched_curated.add(name)
        sites.append(
            {
                "id": int(fields.get("id_number", "0") or 0),
                "name": name,
                "germanName": german_name,
                "countries": ", ".join(countries),
                "codes": codes,
                "region": region,
                "year": int(fields.get("date_inscribed", "0") or 0),
                "category": fields.get("category", ""),
                "danger": fields.get("danger", "0") == "1",
                "note": curated_note
                or short_note(fields.get("short_description", ""))
                or f"Inscribed in {fields.get('date_inscribed', '')}; official description pending.",
            }
        )

    missing = set(curated_lookup) - matched_curated
    if missing:
        print(f"ERROR: curated keys not found in UNESCO XML: {sorted(missing)}", file=sys.stderr)
        return 1

    sites.sort(key=lambda s: (s["countries"].split(",")[0].strip().lower(), s["year"], s["name"].lower()))
    payload = {
        "source": (
            "UNESCO World Heritage Centre official list "
            "(whc.unesco.org/en/list/xml), accessed 2026-12-20. "
            "Every listed property worldwide. German names and short "
            "notes for 34 sites in Germany, Austria and Switzerland "
            "are curated in LexKraft; other notes are trimmed from "
            "the official short descriptions."
        ),
        "sites": sites,
    }
    out_path = pathlib.Path(args.out)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(
        json.dumps(payload, ensure_ascii=False, indent=1) + "\n", encoding="utf-8"
    )
    print(f"Wrote {len(sites)} sites to {out_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
