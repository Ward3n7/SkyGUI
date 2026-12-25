#!/usr/bin/env python3
"""
Generates GitHub Release notes for SkyGUI strictly for the target/latest version:
1. Extracts ONLY the matching `## <version>` section from CHANGELOG.md (never older versions).
2. If CHANGELOG.md has no section for that version yet—or if new commits landed after
   CHANGELOG.md was last updated—automatically collects those commits from git history
   so unlogged changes are still included cleanly.
"""

from __future__ import annotations

import argparse
import os
import pathlib
import re
import subprocess
from typing import Iterable

SECTION_HEADER_RE = re.compile(r"^##\s+\[?v?([^\]\s]+)\]?(?:\s+.*)?$")


def normalize_version(raw: str) -> str:
    text = (raw or "").strip()
    if text.lower().startswith("skygui-"):
        text = text[len("skygui-"):].strip()
    if text.lower().startswith("v") and len(text) > 1 and text[1].isdigit():
        text = text[1:]
    return text


def extract_version_section(changelog_text: str, target_version: str) -> str:
    """Returns ONLY the body of the matching `## <target_version>` block (excluding older versions)."""
    target = normalize_version(target_version)
    if not changelog_text or not target:
        return ""

    lines = changelog_text.splitlines()
    collecting = False
    collected: list[str] = []

    for line in lines:
        match = SECTION_HEADER_RE.match(line.strip())
        if match:
            section_ver = normalize_version(match.group(1))
            if collecting:
                break
            if section_ver == target:
                collecting = True
            continue
        if collecting:
            collected.append(line)

    return "\n".join(collected).strip()


def run_git(args: list[str]) -> str:
    try:
        out = subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL, text=True)
        return out.strip()
    except subprocess.CalledProcessError:
        return ""


def is_ancestor(ancestor: str, descendant: str = "HEAD") -> bool:
    return subprocess.call(
        ["git", "merge-base", "--is-ancestor", ancestor, descendant],
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    ) == 0


def find_previous_tag(current_ref: str) -> str:
    tags_raw = run_git(["tag", "--sort=-v:refname"])
    tags = [t.strip() for t in tags_raw.splitlines() if t.strip()]
    cur_norm = normalize_version(current_ref)
    for tag in tags:
        if tag == current_ref or normalize_version(tag) == cur_norm:
            continue
        if is_ancestor(tag, "HEAD"):
            return tag
    return ""


def collect_commits(since_ref: str, head_ref: str = "HEAD", limit: int = 40) -> list[str]:
    rev_range = f"{since_ref}..{head_ref}" if since_ref else head_ref
    log_raw = run_git(["log", rev_range, "--no-merges", f"--max-count={limit}", "--pretty=format:%s (%h)"])
    bullets: list[str] = []
    for line in log_raw.splitlines():
        clean = line.strip()
        if not clean:
            continue
        if clean.lower().startswith(("chore(release):", "release:")):
            continue
        bullets.append(f"- {clean}")
    return bullets


def last_changelog_commit(changelog_path: str) -> str:
    return run_git(["log", "-n", "1", "--pretty=format:%H", "--", changelog_path])


def pick_since_ref(prev_tag: str, changelog_commit: str) -> str:
    if prev_tag and changelog_commit:
        return changelog_commit if is_ancestor(prev_tag, changelog_commit) else prev_tag
    return prev_tag or changelog_commit


def build_release_notes(
    target_tag: str,
    changelog_path: str = "CHANGELOG.md",
    repo: str = "",
) -> str:
    version = normalize_version(target_tag)
    changelog_file = pathlib.Path(changelog_path)
    changelog_text = changelog_file.read_text("utf-8") if changelog_file.exists() else ""

    section_body = extract_version_section(changelog_text, version)
    prev_tag = find_previous_tag(target_tag)
    cl_commit = last_changelog_commit(changelog_path)

    parts: list[str] = []
    if section_body:
        parts.append(section_body)
        # Also catch any commits made after CHANGELOG.md was last edited
        extra_commits = collect_commits(cl_commit) if cl_commit else []
        if extra_commits:
            parts.append("### Unlogged Changes\n" + "\n".join(extra_commits))
    else:
        since_ref = pick_since_ref(prev_tag, cl_commit)
        commits = collect_commits(since_ref)
        if commits:
            parts.append("### Changes\n" + "\n".join(commits))
        else:
            parts.append(f"Release `{target_tag}`.")

    if repo and prev_tag:
        parts.append(f"**Full Changelog**: https://github.com/{repo}/compare/{prev_tag}...{target_tag}")

    return "\n\n".join(p for p in parts if p.strip()).strip() + "\n"


def main(argv: Iterable[str] | None = None) -> None:
    parser = argparse.ArgumentParser(description="Extract latest-version release notes for GitHub Releases.")
    parser.add_argument("--tag", required=True, help="Release tag name (e.g. v0.0.4 or 0.0.4)")
    parser.add_argument("--changelog", default="CHANGELOG.md", help="Path to CHANGELOG.md")
    parser.add_argument("--repo", default=os.environ.get("GITHUB_REPOSITORY", ""), help="owner/repo for compare link")
    parser.add_argument("--out", default="release_notes.md", help="Output markdown path")
    args = parser.parse_args(list(argv) if argv is not None else None)

    notes = build_release_notes(args.tag, args.changelog, args.repo)
    pathlib.Path(args.out).write_text(notes, "utf-8")
    print(f"Wrote release notes for {args.tag} to {args.out}")


if __name__ == "__main__":
    main()
