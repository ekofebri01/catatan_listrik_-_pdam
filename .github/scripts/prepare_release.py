#!/usr/bin/env python3
"""Menyiapkan rilis otomatis APK di GitHub Actions:
- Membaca versi terakhir dari version.json (fallback: app/build.gradle.kts)
- Menaikkan versionCode (+1) dan angka patch pada versionName (atau pakai override manual)
- Mengekstrak changelog / What's New dari riwayat commit sejak tag rilis terakhir
- Memperbarui app/build.gradle.kts (tanpa menyentuh signingConfigs), version.json, dan RELEASE_NOTES.md
"""

from __future__ import annotations

import datetime as dt
import json
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
GRADLE_FILE = ROOT / "app" / "build.gradle.kts"
VERSION_JSON_FILE = ROOT / "version.json"
RELEASE_NOTES_FILE = ROOT / "RELEASE_NOTES.md"

DEFAULT_REPO = "ekofebri01/catatan_listrik_-_pdam"
FALLBACK_CHANGELOG = ["Pembaruan performa dan perbaikan bug."]


def run_git(*args: str) -> str:
    result = subprocess.run(
        ["git", *args],
        cwd=ROOT,
        capture_output=True,
        text=True,
        check=False,
    )
    return result.stdout.strip()


def read_current_version() -> tuple[int, str]:
    if VERSION_JSON_FILE.exists():
        data = json.loads(VERSION_JSON_FILE.read_text(encoding="utf-8"))
        code = int(data.get("versionCode", 0))
        name = str(data.get("versionName", "")).strip()
        if code > 0 and name:
            return code, name

    gradle_text = GRADLE_FILE.read_text(encoding="utf-8")
    code_match = re.search(r"versionCode\s*=\s*(\d+)", gradle_text)
    name_match = re.search(r'versionName\s*=\s*"([^"]+)"', gradle_text)
    code = int(code_match.group(1)) if code_match else 1
    name = name_match.group(1).strip() if name_match else "1.0"
    return code, name


def bump_patch(version_name: str) -> str:
    cleaned = version_name.strip().lstrip("vV")
    parts = [p for p in cleaned.split(".") if p.isdigit()]
    if len(parts) == 0:
        return "1.0.1"
    if len(parts) == 1:
        return f"{parts[0]}.0.1"
    if len(parts) == 2:
        return f"{parts[0]}.{parts[1]}.1"
    major, minor, patch = int(parts[0]), int(parts[1]), int(parts[2])
    return f"{major}.{minor}.{patch + 1}"


def collect_changelog() -> tuple[list[str], str]:
    last_tag = run_git("describe", "--tags", "--abbrev=0", "--match", "v*")
    if last_tag:
        raw_log = run_git("log", f"{last_tag}..HEAD", "--no-merges", "--pretty=format:%s")
        range_label = f"sejak rilis {last_tag}"
    else:
        raw_log = run_git("log", "-n", "10", "--no-merges", "--pretty=format:%s")
        range_label = "dari riwayat commit terbaru"

    items: list[str] = []
    seen: set[str] = set()
    for line in raw_log.splitlines():
        msg = line.strip()
        if not msg:
            continue
        lower = msg.lower()
        if "[skip ci]" in lower or lower.startswith("chore(release):"):
            continue
        if msg not in seen:
            seen.add(msg)
            items.append(msg)

    if not items:
        items = list(FALLBACK_CHANGELOG)

    return items, range_label


def update_gradle_version(new_code: int, new_name: str) -> None:
    content = GRADLE_FILE.read_text(encoding="utf-8")
    updated, code_count = re.subn(
        r"(versionCode\s*=\s*)\d+",
        rf"\g<1>{new_code}",
        content,
        count=1,
    )
    updated, name_count = re.subn(
        r'(versionName\s*=\s*)"[^"]+"',
        rf'\g<1>"{new_name}"',
        updated,
        count=1,
    )
    if code_count != 1 or name_count != 1:
        raise RuntimeError(
            "Gagal menemukan versionCode/versionName di app/build.gradle.kts."
        )
    GRADLE_FILE.write_text(updated, encoding="utf-8")


def write_outputs(values: dict[str, str]) -> None:
    github_output = os.environ.get("GITHUB_OUTPUT")
    if not github_output:
        return
    with open(github_output, "a", encoding="utf-8") as handle:
        for key, value in values.items():
            handle.write(f"{key}={value}\n")


def main() -> int:
    repo = os.environ.get("GITHUB_REPOSITORY", DEFAULT_REPO).strip() or DEFAULT_REPO
    override_name = os.environ.get("VERSION_NAME_OVERRIDE", "").strip().lstrip("vV")

    current_code, current_name = read_current_version()
    new_code = current_code + 1
    new_name = override_name if override_name else bump_patch(current_name)
    tag_name = f"v{new_name}"
    apk_name = f"ListrikPDAM-{tag_name}.apk"
    release_date = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d")
    apk_url = f"https://github.com/{repo}/releases/download/{tag_name}/{apk_name}"

    changelog, range_label = collect_changelog()

    version_payload = {
        "versionCode": new_code,
        "versionName": new_name,
        "releaseDate": release_date,
        "apkUrl": apk_url,
        "changelog": changelog,
        "isMandatory": False,
    }

    bullet_lines = "\n".join(f"- {item}" for item in changelog)
    release_notes = (
        f"## What's New — Listrik & PDAM {tag_name}\n\n"
        f"**Tanggal Rilis:** {release_date}  \n"
        f"**Version Code:** {new_code}\n\n"
        f"### Changelog ({range_label})\n"
        f"{bullet_lines}\n\n"
        f"---\n"
        f"Unduh file `{apk_name}` di bawah ini atau gunakan tombol **Cek Pembaruan** "
        f"di pojok kanan atas aplikasi.\n"
    )

    if os.environ.get("DRY_RUN", "").lower() == "true":
        print(json.dumps(version_payload, ensure_ascii=False, indent=2))
        print("\n--- RELEASE_NOTES.md ---")
        print(release_notes)
        return 0

    update_gradle_version(new_code, new_name)
    VERSION_JSON_FILE.write_text(
        json.dumps(version_payload, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    RELEASE_NOTES_FILE.write_text(release_notes, encoding="utf-8")

    write_outputs(
        {
            "VERSION_CODE": str(new_code),
            "VERSION_NAME": new_name,
            "TAG_NAME": tag_name,
            "APK_NAME": apk_name,
            "RELEASE_DATE": release_date,
        }
    )

    print(f"Prepared release {tag_name} (versionCode={new_code}) from {current_name} ({current_code}).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
