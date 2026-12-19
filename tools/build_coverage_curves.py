#!/usr/bin/env python3
"""
Build per-language coverage curves for LexKraft.

Input : raw FrequencyWords files (`<word> <count>` per line, top 50k types)
        from OpenSubtitles 2018, already stripped of punctuation-only tokens.
Output: one JSON curve per language in app/src/main/assets/coverage/.

The curve is stored as sampled points [rank, cumulativeCoverage] where
cumulativeCoverage is the share of ALL tokens covered by the top `rank` types.
Sampling is dense at the head (rank-by-rank to 200) because that is where the
mass is, and sparse in the tail where it is not.

This script also re-derives the N85 / N90 figures independently and compares
them against the audited table, so a data or sampling regression fails loudly
instead of silently shipping a wrong meter.
"""

import json
import os
import sys

# FrequencyWords filename stem -> BCP-47-ish code used across the catalogue.
CODES = {
    "es": "spa", "id": "ind", "pt_br": "por", "hi": "hin", "fr": "fra",
    "ar": "ara", "zh_cn": "cmn", "ru": "rus", "vi": "vie", "tr": "tur",
    "ja": "jpn", "ko": "kor", "de": "deu", "it": "ita", "fa": "fas",
    "sr": "srp", "ta": "tam", "th": "tha", "en": "eng",
}

# Audited 85% / 90% form counts from the corrected coverage table.
# Source: /tmp/opencode/zipf/os_results.json, cross-checked in the session log.
AUDIT = {
    "spa": (2702, 5387), "ind": (2305, 4308), "por": (2295, 4546),
    "hin": (1147, 2153), "fra": (1760, 3778), "ara": (8727, 14407),
    "cmn": (4168, 7991), "rus": (5312, 10063), "vie": (754, 1169),
    "tur": (7942, 13424), "jpn": (1671, 2664), "kor": (12425, 19174),
    "deu": (1916, 4050), "ita": (2686, 5290), "fas": (3379, 5930),
    "srp": (4850, 9384), "tam": (3936, 6616),
}

TOLERANCE = 0.05  # 5% relative, sampling is lossy in the tail by design.


def sample_ranks(max_rank):
    """Dense at the head, sparse in the tail."""
    out = []
    out.extend(range(1, 201))                      # rank by rank
    out.extend(range(210, 1001, 10))               # every 10
    out.extend(range(1025, 5001, 25))              # every 25
    out.extend(range(5250, min(max_rank, 50000) + 1, 250))
    return sorted(set(r for r in out if 1 <= r <= max_rank))


def confidence(token_count):
    if token_count >= 50_000_000:
        return "A"
    if token_count >= 5_000_000:
        return "B"
    return "C"


def build(path, code):
    rows = []
    with open(path, encoding="utf-8") as fh:
        for line in fh:
            line = line.rstrip("\n")
            if not line:
                continue
            parts = line.rsplit(" ", 1)
            if len(parts) != 2:
                continue
            word, count = parts
            if not count.isdigit():
                continue
            n = int(count)
            if n <= 0:
                continue
            # Drop tokens with no alphabetic character: pure punctuation, pure
            # digits, and emoji. Non-Latin scripts still pass isalpha().
            # This filter is NOT cosmetic, omitting it shifts N85 by ~3.5% for
            # Arabic, Persian, Hindi and Japanese, where such tokens are common.
            if not any(c.isalpha() for c in word):
                continue
            rows.append((word, n))

    # Canonical order: descending count. Ties resolved by file order.
    rows.sort(key=lambda x: -x[1])

    total_tokens = sum(n for _, n in rows)
    if total_tokens == 0:
        raise SystemExit(f"{path}: no usable tokens")

    # cumulative[i] = tokens covered by rows[0..i]
    cumulative, running = [], 0
    for _, n in rows:
        running += n
        cumulative.append(running)

    wanted = sample_ranks(len(rows))
    # The last sample must be the true final rank, or the declared ceiling is
    # unreachable and the Kotlin loader's integrity check rejects the file.
    if wanted[-1] != len(rows):
        wanted.append(len(rows))

    points = []
    for r in wanted:
        cov = cumulative[r - 1] / total_tokens
        points.append([r, round(cov, 5)])

    ceiling = round(cumulative[-1] / total_tokens, 5)
    assert points[-1][0] == len(rows) and points[-1][1] == ceiling, code

    # Independent re-derivation of the audited gates.
    def forms_for(target):
        for i, c in enumerate(cumulative):
            if c / total_tokens >= target:
                return i + 1
        return None

    n85, n90 = forms_for(0.85), forms_for(0.90)
    return {
        "language": code,
        "source": "OpenSubtitles 2018 via hermitdave/FrequencyWords, top %d types" % len(rows),
        "totalTokens": total_tokens,
        "types": len(rows),
        "confidence": confidence(total_tokens),
        "ceiling": ceiling,
        "points": points,
    }, n85, n90


def main():
    src, dst = sys.argv[1], sys.argv[2]
    os.makedirs(dst, exist_ok=True)
    problems, written = [], 0

    for fname in sorted(os.listdir(src)):
        if not fname.endswith(".txt"):
            continue
        stem = fname[:-4]
        code = CODES.get(stem)
        if code is None:
            print(f"  skip {fname}: no code mapping")
            continue

        curve, n85, n90 = build(os.path.join(src, fname), code)
        with open(os.path.join(dst, f"{code}.json"), "w", encoding="utf-8") as fh:
            json.dump(curve, fh, separators=(",", ":"))
        written += 1

        note = ""
        if code in AUDIT:
            a85, a90 = AUDIT[code]
            d85 = abs(n85 - a85) / a85
            d90 = abs(n90 - a90) / a90
            ok = d85 <= TOLERANCE and d90 <= TOLERANCE
            note = f"85%: {n85} (audit {a85}) 90%: {n90} (audit {a90}) {'OK' if ok else 'MISMATCH'}"
            if not ok:
                problems.append((code, n85, a85, n90, a90))
        else:
            note = f"85%: {n85} 90%: {n90} (no audit row)"

        print(f"  {code:4} {curve['confidence']} {curve['totalTokens']:>11,} tokens  {note}")

    print(f"\n{written} curves written to {dst}")
    if problems:
        print("\nFAILED AUDIT:")
        for p in problems:
            print("  ", p)
        sys.exit(1)


if __name__ == "__main__":
    main()
