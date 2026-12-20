#!/usr/bin/env python3
"""
check_unit_vocab.py, fail when a lesson uses a German word it never taught.

Why this exists: the first draft of German unit 1 claimed "100% coverage, by
construction" while fifteen German words in the text were absent from its own
vocabulary list. Reading the unit did not catch it. A script did.

Design notes
────────────
* Column-aware. A table is read by its header: English / IPA / Meaning columns
  are skipped, German columns are taken. Without this the checker reports English
  glosses as unknown German, and a noisy checker gets switched off.
* German is generated, not guessed. Listed verbs yield their six present-tense
  forms (the ending set taught in unit 1); listed ein-word stems yield
  mein/meine/meinen/...; the article paradigms are known once the unit says it
  teaches them.
* Anything the Vocabulary section names is known, including words it names in
  order to excuse them, such as a fixed chunk or a sound-only example. If the
  unit says it, the unit owns it.

Exit code 1 on any unknown token. It must be possible to fail.

Usage:  python3 tools/check_unit_vocab.py content/german
"""

import re
import sys
from pathlib import Path

NAMES = {
    "anna", "weber", "jonas", "klein", "lena", "fischer",
    "tom", "berger", "jan", "nina", "max",
    # the letter pair, not a word
    "ss",
}

# Columns whose header marks them as not-German.
SKIP_HEADERS = ("english", "ipa", "meaning", "where the sound", "notation", "means",
                "spoken", "written", "ending", "why",
                "negating", "word", "when",
                "what the spelling", "who")

ENGLISH_RESIDUE = {
    "a", "an", "and", "answer", "as", "at", "back", "book", "by", "clearing", "copy",
    "different", "diphthong", "ending", "equal", "example", "expected", "final", "fog",
    "front", "given", "heard", "like", "made", "me", "model", "mouth", "night", "only",
    "person", "same", "schwa", "seen", "sofa", "soon", "sound", "spoken", "stem", "this",
    "understood", "us", "vowel", "where", "whispered", "word", "written", "add", "change",
    "no", "nothing", "umlaut", "accusative", "nominative", "dative", "feminine", "masculine",
    "neuter", "singular", "plural", "adds", "drop", "keeps", "only",
    # English grammar labels used as table row labels from unit 4 on
    "weak", "mixed", "strong",
}

VERB_ENDINGS = ("e", "st", "t", "en", "t", "en")


def present_forms(infinitive: str) -> set[str]:
    if not infinitive.endswith("en"):
        return set()
    stem = infinitive[:-2]
    return {stem + suf for suf in VERB_ENDINGS} | {infinitive}


def ein_forms(stem: str) -> set[str]:
    return {stem + suf for suf in ("", "e", "en", "em", "er", "es")}


def plural_form(lemma: str, notation: str) -> set[str]:
    if not notation:
        return set()
    # Lowercase before applying the umlaut: an initial umlaut vowel (Apfel -> Äpfel)
    # would otherwise be missed because only the lowercase letter is searched.
    stem, umlaut = lemma.lower(), notation.startswith("¨")
    if umlaut:
        notation = notation[1:]
        for a, b in (("au", "äu"), ("a", "ä"), ("o", "ö"), ("u", "ü")):
            if a in stem:
                i = stem.rfind(a)
                stem = stem[:i] + b + stem[i + len(a):]
                break
    if notation == "-":
        return {stem}
    if notation.startswith("-"):
        return {stem + notation[1:]}
    return set()


def parse_vocab(section: str) -> set[str]:
    known: set[str] = set()

    # paradigm forms written in parentheses: haben (habe, hast, hat, ...)
    for m in re.finditer(r"\(([^)]*)\)", section):
        for t in re.findall(r"[a-zäöüß]{2,}", m.group(1)):
            known.add(t)

    # everything named in backticks is owned by the unit
    for span in re.findall(r"`([^`]+)`", section):
        for t in re.findall(r"[A-Za-zÄÖÜäöüß]+", span):
            known.add(t.lower())

    for line in section.splitlines():
        for chunk in re.split(r"\s·\s", line):
            plain = re.sub(r"\*\([^)]*\)\*|\([^)]*\)", "", chunk).strip().strip("*_ ")
            if ":" in plain:              # "**Adjectives (9)**: schön" -> "schön"
                plain = plain.rsplit(":", 1)[1].strip().strip("*_ ")
            if not plain:
                continue

            m = re.match(r"^(der|die|das)\s+([A-ZÄÖÜ][\wäöüß-]*)\s*,\s*(¨?-?[a-zäöüß]*)", plain)
            if m:
                article, lemma, notation = m.groups()
                known.add(article.lower())
                known.add(lemma.lower())
                plurals = plural_form(lemma, notation)
                known |= {f.lower() for f in plurals}
                # Dative plural adds -n unless the plural already ends in -n or -s.
                # Source: de.wikipedia "Dativ" (Dativ-en bzw. -n, Plural) and
                # en.wikipedia "German declension" (Nouns).
                for pf in plurals:
                    if not pf.lower().endswith(("n", "s")):
                        known.add((pf + "n").lower())
                continue

            # a bare German word, alone on a chunk: a verb, an adjective, a particle
            m = re.fullmatch(r"\**([A-Za-zÄÖÜäöüß]+)\**", plain)
            if m:
                w = m.group(1).lower()
                known.add(w)
                known |= present_forms(w)
                if "adjective" in line.lower():
                    # adjectives are declined before a noun
                    for suf in ("e", "en", "er", "es", "em"):
                        known.add(w + suf)
                continue

            m = re.match(r"^([A-Za-zÄÖÜäöüß]+)-\s*$", plain)
            if m:
                known |= ein_forms(m.group(1).lower())
                continue

            # free text inside the vocabulary section: take its German words
            for t in re.findall(r"\b[a-zäöüß]{2,}\b", plain):
                known.add(t)
            for t in re.findall(r"\b[A-ZÄÖÜ][a-zäöüß]+\b", plain):
                known.add(t.lower())

    # ein-word stems written anywhere in the section
    for m in re.finditer(r"([A-Za-zÄÖÜäöüß]{2,})-\s*(?=[·,;\s]|$)", section):
        known |= ein_forms(m.group(1).lower())

    # article paradigms, if the unit says it teaches them
    if "article" in section.lower():
        known |= {"der", "die", "das", "den", "dem", "des",
                  "ein", "eine", "einen", "einem", "einer", "eines"}

    return known


def read_tables(text: str) -> list[list[list[str]]]:
    """Return tables as lists of rows; each row is a list of cells."""
    tables, current = [], []
    for line in text.splitlines():
        s = line.strip()
        if s.startswith("|"):
            if re.fullmatch(r"[|\-: ]+", s):
                continue
            current.append([c.strip() for c in s.strip("|").split("|")])
        else:
            if current:
                tables.append(current)
                current = []
    if current:
        tables.append(current)
    return tables


def german_strings(path: Path) -> list[str]:
    text = path.read_text(encoding="utf-8")
    out: list[str] = []

    for line in text.splitlines():
        s = line.strip()
        if s.startswith(">"):
            out.append(s.lstrip("> ").strip())

    for table in read_tables(text):
        header = [c.lower() for c in table[0]]
        keep = [i for i, h in enumerate(header) if not any(k in h for k in SKIP_HEADERS)]
        # Dialogue tables: an empty first header marks speaker labels, not German content.
        if header and header[0] == "":
            keep = [i for i in keep if i != 0]
        if not keep:
            keep = list(range(len(header))) if len(header) < 3 else [0]
        for row in table[1:]:
            for i in keep:
                if i < len(row):
                    out.append(row[i])

    # sound-only examples are declared as such in their own table cell
    for table in read_tables(text):
        for row in table:
            if any("sound example" in c.lower() for c in row):
                out_and_mark = row[0].strip().strip("*")
                if out_and_mark:
                    NAMES.add(out_and_mark.lower())

    # numbered questions/answers in the two German-input leaves. The Speak
    # prompts are English, so that leaf is not scanned. Found 2026-12-15:
    # unit 6 had "es gibt" in a numbered Recombine question and the audit
    # did not see it.
    for block in re.split(r"(?m)^## ", text)[1:]:
        title = block.splitlines()[0]
        if not any(k in title for k in ("Listen", "Recombine", "Use")):
            continue
        collecting = False
        for line in block.splitlines()[1:]:
            s = line.strip()
            if re.match(r"^\d+\.\s", s):
                out.append(s)
                collecting = True
            elif collecting and s and not s.startswith((">", "**", "|", "---")):
                out.append(s)
            else:
                collecting = False

    return out


def soft_strings(path: Path) -> list[str]:
    """Inline code spans that read as sentences. Explanatory, so not hard claims."""
    out = []
    for span in re.findall(r"`([^`]+)`", path.read_text(encoding="utf-8")):
        t = span.strip()
        if " " not in t:
            continue
        if any(k in t for k in ("/", "_", ".wiki", ": ", "http")):
            continue          # source citations, not lesson text
        out.append(t)
    return out


def _unused(path: Path) -> list[str]:
    out: list[str] = []

    return out


def tokens(strings: list[str]) -> set[str]:
    found = set()
    for s in strings:
        # Branch tags ([1], [DE], [AT], [CH]) are engine markers, not German.
        s = re.sub(r"^\s*\[(?:\d+|DE|AT|CH|JOB|STUDY)\]\s*", "", s)
        s = re.sub(r"\*\([^)]*\)\*", "", s).replace("*", "")
        for t in re.findall(r"[A-Za-zÄÖÜäöüß]{2,}", s):
            found.add(t.lower())
    return found


def main(root: str) -> int:
    base = Path(root)
    units = sorted(base.glob("unit-*.md"))
    if not units:
        print(f"no unit files in {base}")
        return 2

    cumulative: set[str] = set()
    failed = 0

    for path in units:
        text = path.read_text(encoding="utf-8")
        low = text.lower()
        start = low.find("## vocabulary")
        if start < 0:
            start = low.find("vocabulary:")
        if start < 0:
            print(f"{path.name}: NO VOCABULARY SECTION, cannot audit")
            failed += 1
            continue
        stop = low.find("## what this unit does not do", start)
        section = text[start: stop if stop > 0 else len(text)]

        cumulative |= parse_vocab(section)
        seen = tokens(german_strings(path))
        unknown = sorted(
            t for t in seen
            if t not in cumulative and t not in NAMES and t not in ENGLISH_RESIDUE
        )
        soft = sorted(
            t for t in tokens(soft_strings(path))
            if t not in cumulative and t not in NAMES and t not in ENGLISH_RESIDUE
            and t not in seen
        )

        print(f"{path.name}: {len(seen)} German tokens: "
              f"{'OK' if not unknown else str(len(unknown)) + ' UNKNOWN'}")
        if unknown:
            failed += 1
            print("    HARD:", ", ".join(unknown))
        if soft:
            print("    review (inline code, not a lesson claim):", ", ".join(soft))

    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1] if len(sys.argv) > 1 else "content/german"))
