#!/usr/bin/env bash
set -euo pipefail

# Computes Semantic Version (MAJOR.MINOR.PATCH) from git commit history
# using Conventional Commits:
# - <type>!: or BREAKING CHANGE : MAJOR + 1, MINOR = 0, PATCH = 0
# - feat / feat(...)            : MINOR + 1, PATCH = 0
# - any other commit            : PATCH + 1

MAJOR=0
MINOR=0
PATCH=0

re_breaking='^[a-z]+(\([^)]+\))?!:'
re_feat='^feat(\([^)]+\))?:'

while IFS= read -r subject; do
    [ -z "$subject" ] && continue
    if [[ "$subject" =~ $re_breaking ]] || [[ "$subject" == *"BREAKING CHANGE"* ]]; then
        MAJOR=$((MAJOR + 1))
        MINOR=0
        PATCH=0
    elif [[ "$subject" =~ $re_feat ]]; then
        MINOR=$((MINOR + 1))
        PATCH=0
    else
        PATCH=$((PATCH + 1))
    fi
done < <(git log --reverse --format="%s" HEAD 2>/dev/null || true)

echo "${MAJOR}.${MINOR}.${PATCH}"
