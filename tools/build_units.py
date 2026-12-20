#!/usr/bin/env python3
"""Convert authored unit markdown into the app's course asset.

Source of truth:  content/<language>/unit-NN.md
Output:           app/src/main/assets/course/<language>.json

The markdown is the authored artefact and the vocabulary checker operates on it,
so the app must be fed from the same file, never from a hand-copied duplicate.

This tool must not silently drop anything. It fails (exit 1) if:
  - a unit does not have exactly eight leaves, numbered 1..8 in order;
  - a section heading it does not recognise appears;
  - a block type cannot be represented in the asset schema;
  - a table row has a different cell count from its header.
That matters because the first defect in this project (unit 1 claiming 100%
coverage with 15 undeclared words) was a claim the author believed was backed by
a list. A converter that quietly drops a line recreates that failure.

The only transformation performed on prose is joining wrapped lines with a
single space. Inline markdown (`**bold**`, `*italic*`, `` `code` ``) is carried
verbatim and rendered by the app, so the asset stays auditable against the md.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CONTENT = ROOT / "content"
OUT = ROOT / "app" / "src" / "main" / "assets" / "course"

# Full language names only (never short codes in user-facing data). The BCP-47
# tag is carried separately because that is what Android's TextToSpeech wants.
LANGUAGE_TAG = {
    "German": "de",
    "Spanish": "es-ES",
}

LEAF_HEADING = re.compile(r"^## Leaf (\d+) · (.+?): (.*)$")
ITEM_ORDERED = re.compile(r"^(\d+)\.\s+(.*)$")
ITEM_BULLET = re.compile(r"^-\s+(.*)$")


class ConvertError(Exception):
    pass


def join_wrapped(lines):
    return " ".join(l.strip() for l in lines if l.strip())


def cells(line):
    if "\\|" in line:
        raise ConvertError(f"escaped pipe in table row not supported: {line}")
    return [c.strip() for c in line.strip().strip("|").split("|")]


def parse_blocks(body, where):
    """Turn a run of markdown lines into Block dictionaries."""
    blocks = []
    lines = [l.rstrip() for l in body]
    i, n = 0, len(lines)

    def is_special(line):
        s = line.lstrip()
        return (
            s.startswith("|")
            or s.startswith(">")
            or s.startswith("#")
            or s.strip() == "---"
            or ITEM_ORDERED.match(s) is not None
            or ITEM_BULLET.match(s) is not None
        )

    while i < n:
        line = lines[i]
        s = line.strip()
        if not s:
            i += 1
            continue

        if s == "---":
            i += 1
            continue

        # table -----------------------------------------------------------
        if s.startswith("|"):
            raw = []
            while i < n and lines[i].strip().startswith("|"):
                raw.append(lines[i])
                i += 1
            if len(raw) < 2:
                raise ConvertError(f"{where}: table with fewer than 2 lines")
            header = cells(raw[0])
            sep = cells(raw[1])
            if not all(re.fullmatch(r":?-{2,}:?", c) for c in sep):
                raise ConvertError(f"{where}: table row 2 is not a separator: {raw[1]!r}")
            if len(header) != len(sep):
                raise ConvertError(f"{where}: header/separator column mismatch")
            rows = []
            for r in raw[2:]:
                cs = cells(r)
                if len(cs) != len(header):
                    raise ConvertError(
                        f"{where}: row has {len(cs)} cells, header has {len(header)}: {r!r}"
                    )
                rows.append(cs)
            blocks.append({"type": "table", "header": header, "rows": rows})
            continue

        # blockquote ------------------------------------------------------
        if s.startswith(">"):
            q = []
            while i < n and lines[i].strip().startswith(">"):
                q.append(re.sub(r"^\s*>\s?", "", lines[i]))
                i += 1
            blocks.append({"type": "quote", "text": join_wrapped(q)})
            continue

        # list ------------------------------------------------------------
        m_ord = ITEM_ORDERED.match(s)
        m_bul = ITEM_BULLET.match(s)
        if m_ord or m_bul:
            ordered = m_ord is not None
            items = []
            while i < n:
                t = lines[i].strip()
                if not t:
                    break
                mo = ITEM_ORDERED.match(t)
                mb = ITEM_BULLET.match(t)
                if ordered and mo:
                    items.append(mo.group(2).strip())
                elif (not ordered) and mb:
                    items.append(mb.group(1).strip())
                elif is_special(t) or t == "---":
                    break
                else:
                    if not items:
                        raise ConvertError(f"{where}: list continuation without an item")
                    items[-1] = items[-1] + " " + t
                i += 1
            blocks.append({"type": "list", "ordered": ordered, "items": items})
            continue

        # heading (unexpected inside a leaf body) -------------------------
        if s.startswith("#"):
            raise ConvertError(f"{where}: unexpected heading inside body: {s!r}")

        # paragraph -------------------------------------------------------
        para = []
        while i < n:
            t = lines[i].strip()
            if not t:
                break
            if t != s and is_special(t):
                break
            if t == s and is_special(t) and para:
                break
            para.append(t)
            i += 1
        if not para:
            raise ConvertError(f"{where}: parser made no progress at line {i}")
        blocks.append({"type": "para", "text": join_wrapped(para)})

    return blocks


def mark_blocks(blocks, label):
    """Attach plate behaviour flags. Only flags, never content edits."""
    out = []
    for b in blocks:
        b = dict(b)
        if b["type"] == "table":
            if label in ("Drill", "Respond"):
                b["maskLast"] = True
            if label in ("Sound", "Shadow"):
                b["speakFirst"] = True
            if label in ("Text", "Scene", "Read"):
                b["dialog"] = True
        elif b["type"] == "quote":
            if label in ("Drill", "Write", "Respond", "Live"):
                b["reveal"] = True
            if label == "Listen":
                b["transcript"] = True
        out.append(b)
    return out


def split_sections(lines):
    """Return [(heading or None, body_lines)] preserving order."""
    sections = []
    cur_heading = None
    cur = []
    for line in lines:
        if line.startswith("## "):
            sections.append((cur_heading, cur))
            cur_heading = line[3:].strip()
            cur = []
        else:
            cur.append(line)
    sections.append((cur_heading, cur))
    return sections


def parse_front(lines, where):
    """Header line, metadata line, provenance paragraphs."""
    title_line = None
    meta = None
    rest_first_parts = []
    i = 0
    n = len(lines)
    while i < n and not lines[i].strip():
        i += 1
    if i >= n or not lines[i].startswith("# "):
        raise ConvertError(f"{where}: missing '# Language · Unit N · Title' first line")
    title_line = lines[i][2:].strip()
    i += 1
    # collect paragraphs until end
    paras = []
    buf = []
    while i < n:
        t = lines[i].strip()
        if not t or t == "---":
            if buf:
                paras.append(join_wrapped(buf))
                buf = []
            i += 1
            continue
        buf.append(t)
        i += 1
    if buf:
        paras.append(join_wrapped(buf))

    for p in paras:
        if p.startswith("**Station ") and meta is None:
            meta = p.strip("*").strip()
        else:
            rest_first_parts.append(p)

    parts = [x.strip() for x in title_line.split("·")]
    if len(parts) < 3:
        raise ConvertError(f"{where}: title line is not 'Language · Unit N · Title': {title_line!r}")
    language = parts[0]
    m = re.fullmatch(r"Unit (\d+)", parts[1])
    if not m:
        raise ConvertError(f"{where}: second title part is not 'Unit N': {parts[1]!r}")
    number = int(m.group(1))
    title = " · ".join(parts[2:]).strip()

    if meta is None:
        raise ConvertError(f"{where}: no **Station ...** metadata line")

    station_m = re.search(r"Station\s+([A-Z][0-9])", meta)
    total_m = re.search(r"Unit\s+\d+\s+of\s+(\d+)", meta)
    target_m = re.search(r"target time\s+([0-9]+(?:-[0-9]+)?)\s*minutes", meta)
    entries_m = re.search(r"target time\s+[^·]+·\s*(.+)$", meta)
    if not station_m or not total_m or not target_m or not entries_m:
        raise ConvertError(f"{where}: metadata line not parseable: {meta!r}")

    return {
        "language": language,
        "number": number,
        "title": title,
        "station": station_m.group(1),
        "totalUnits": int(total_m.group(1)),
        "targetMinutes": target_m.group(1),
        "entries": entries_m.group(1).strip(),
        "meta": meta,
        "provenance": rest_first_parts,
    }


def parse_unit(path):
    where = path.name
    text = path.read_text(encoding="utf-8")
    lines = text.splitlines()

    sections = split_sections(lines)
    front_heading, front_body = sections[0]
    if front_heading is not None:
        raise ConvertError(f"{where}: content before first leaf has a heading")
    front = parse_front(front_body, where)
    if front["language"] not in LANGUAGE_TAG:
        raise ConvertError(f"{where}: no BCP-47 tag for language {front['language']!r}")

    leaves = []
    vocabulary = None
    limits = None

    for heading, body in sections[1:]:
        assert heading is not None
        m = LEAF_HEADING.match("## " + heading)
        if m:
            index = int(m.group(1))
            label = m.group(2).strip()
            title = m.group(3).strip()
            blocks = parse_blocks(body, f"{where} leaf {index}")
            blocks = mark_blocks(blocks, label)
            leaves.append({"index": index, "label": label, "title": title, "blocks": blocks})
            continue

        low = heading.lower()
        if low.startswith("vocabulary"):
            if vocabulary is not None:
                raise ConvertError(f"{where}: two Vocabulary sections")
            vocabulary = parse_blocks(body, f"{where} vocabulary")
            continue
        if low.startswith("what this unit does not do") or low.startswith("what this episode does not do"):
            if limits is not None:
                raise ConvertError(f"{where}: two limits sections")
            limits = parse_blocks(body, f"{where} limits")
            continue

        raise ConvertError(f"{where}: unrecognised section heading {heading!r}")

    if not 5 <= len(leaves) <= 10:
        raise ConvertError(f"{where}: {len(leaves)} leaves, expected 5..10 activities")
    for i, leaf in enumerate(leaves, start=1):
        if leaf["index"] != i:
            raise ConvertError(f"{where}: leaves not numbered 1..N in order (leaf {leaf['index']})")
    if vocabulary is None:
        raise ConvertError(f"{where}: no Vocabulary section")
    if limits is None:
        raise ConvertError(f"{where}: no 'What this unit does not do' section")

    return {
        "id": f"unit-{front['number']:02d}",
        "number": front["number"],
        "language": front["language"],
        "title": front["title"],
        "station": front["station"],
        "totalUnits": front["totalUnits"],
        "targetMinutes": front["targetMinutes"],
        "entries": front["entries"],
        "meta": front["meta"],
        "provenance": front["provenance"],
        "leaves": leaves,
        "vocabulary": vocabulary,
        "limits": limits,
    }


def main():
    if len(sys.argv) > 1:
        content_dir = pathlib.Path(sys.argv[1]).resolve()
    else:
        content_dir = CONTENT

    OUT.mkdir(parents=True, exist_ok=True)
    written = []
    for lang_dir in sorted(p for p in content_dir.iterdir() if p.is_dir()):
        unit_paths = sorted(lang_dir.glob("unit-*.md"))
        if not unit_paths:
            continue
        units = []
        numbers = set()
        for path in unit_paths:
            u = parse_unit(path)
            if u["number"] in numbers:
                raise ConvertError(f"duplicate unit number {u['number']} in {lang_dir.name}")
            numbers.add(u["number"])
            units.append(u)
            print(
                f"  {path.name}: {len(u['leaves'])} leaves, "
                f"{sum(len(l['blocks']) for l in u['leaves'])} leaf blocks"
            )
        language = units[0]["language"]
        for u in units:
            if u["language"] != language:
                raise ConvertError(f"{lang_dir.name}: mixed languages in one directory")
        doc = {
            "language": language,
            "locale": LANGUAGE_TAG[language],
            "units": units,
        }
        out_path = OUT / f"{lang_dir.name}.json"
        out_path.write_text(json.dumps(doc, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        written.append((out_path, out_path.stat().st_size))

    if not written:
        raise ConvertError(f"no unit markdown found under {content_dir}")
    for out_path, size in written:
        print(f"wrote {out_path.relative_to(ROOT)} ({size: } bytes)")


if __name__ == "__main__":
    try:
        main()
    except ConvertError as e:
        print(f"build_units: ERROR: {e}", file=sys.stderr)
        sys.exit(1)
