"""Drafts release notes from the changes merged into the current branch since the last v* tag.

    python3 scripts/release_notes.py --version 1.1.0 \
        --play-out fastlane/metadata/android/en-US/changelogs/default.txt \
        --markdown-out "$RUNNER_TEMP/notes.md"

Reads PR titles from merge commits ("Merge pull request #12 from ..." with the title as the body) and
squash commits ("feat(x): title (#12)"). Commits that were rebased onto main keep their own subject.
The Play "What's new" text keeps only user-facing changes (feat and fix), newest first, without
repeats, and stays under Play's 500 characters; the Markdown lists every change for the release PR.
Both are drafts: edit them on the release branch before approving the release.
"""

from __future__ import annotations

import argparse
import re
import subprocess
from pathlib import Path

PLAY_LIMIT = 500
MERGE_SUBJECT = re.compile(r"^Merge pull request #(\d+) from ")
SQUASH_SUBJECT = re.compile(r"^(.*) \(#(\d+)\)$")
CONVENTIONAL = re.compile(r"^(?P<type>\w+)(?:\([^)]*\))?!?:\s*(?P<text>.+)$")
FALLBACK_PLAY_NOTE = "Bug fixes and improvements."


def git(*args: str) -> str:
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def last_tag() -> str | None:
    result = subprocess.run(
        ["git", "describe", "--tags", "--abbrev=0", "--match", "v*"],
        capture_output=True,
        text=True,
        check=False,
    )
    return result.stdout.strip() or None


def merged_changes(since: str | None) -> list[tuple[int | None, str]]:
    """(PR number or None, title) for each change on the first-parent line since [since], oldest first."""
    revision = f"{since}..HEAD" if since else "HEAD"
    log = git("log", "--first-parent", "--reverse", "--format=%s%x1f%b%x1e", revision)
    changes: list[tuple[int | None, str]] = []
    for entry in filter(None, (chunk.strip("\n") for chunk in log.split("\x1e"))):
        subject, _, body = entry.partition("\x1f")
        if match := MERGE_SUBJECT.match(subject):
            title = next((line.strip() for line in body.splitlines() if line.strip()), "")
            changes.append((int(match.group(1)), title or subject))
        elif match := SQUASH_SUBJECT.match(subject):
            changes.append((int(match.group(2)), match.group(1)))
        elif not subject.startswith("chore(release):"):
            changes.append((None, subject))
    return changes


def play_line(title: str) -> str | None:
    """A user-facing sentence for a feat or fix PR title, or None for anything else."""
    match = CONVENTIONAL.match(title)
    if not match or match.group("type") not in ("feat", "fix"):
        return None
    text = match.group("text").strip().rstrip(".")
    return f"• {text[0].upper()}{text[1:]}."


def play_notes(changes: list[tuple[int | None, str]]) -> str:
    """Newest changes first, as many as fit in Play's limit."""
    lines: list[str] = []
    for _, title in reversed(changes):
        line = play_line(title)
        if line and line not in lines and len("\n".join([*lines, line])) <= PLAY_LIMIT:
            lines.append(line)
    return "\n".join(lines) or FALLBACK_PLAY_NOTE


def markdown_notes(version: str, since: str | None, changes: list[tuple[int | None, str]], play: str) -> str:
    scope = f"since {since}" if since else "so far (no earlier v* tag)"
    listed = "\n".join(f"- {title} (#{number})" if number else f"- {title}" for number, title in changes)
    return (
        f"Release v{version}. Changes merged {scope}:\n\n{listed or '- No changes found.'}\n\n"
        f'Draft Play Store "What\'s new" (fastlane/metadata/android/en-US/changelogs/default.txt), '
        f"edit it on this branch before approving:\n\n```\n{play}\n```\n"
    )


def main() -> None:
    parser = argparse.ArgumentParser(description="Draft release notes from merged pull requests.")
    parser.add_argument("--version", required=True)
    parser.add_argument("--play-out", type=Path, required=True)
    parser.add_argument("--markdown-out", type=Path, required=True)
    args = parser.parse_args()

    since = last_tag()
    changes = merged_changes(since)
    play = play_notes(changes)
    args.play_out.parent.mkdir(parents=True, exist_ok=True)
    args.play_out.write_text(play + "\n", encoding="utf-8")
    args.markdown_out.write_text(markdown_notes(args.version, since, changes, play), encoding="utf-8")
    print(f"{len(changes)} changes since {since or 'the start'}")


if __name__ == "__main__":
    main()
