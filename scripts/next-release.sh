#!/usr/bin/env bash
# Prints the release notes that GitHub would generate if the main branch were released now.
# Nothing is created on GitHub. Requires the gh command and write access to the repository.
set -euo pipefail

repo=komapper/komapper
previous=$(gh api "repos/$repo/releases/latest" --jq .tag_name)

# The tag does not exist yet. "main" stands in for it, so that the "Full Changelog" link works.
gh api "repos/$repo/releases/generate-notes" \
  -f tag_name=main \
  -f target_commitish=main \
  -f previous_tag_name="$previous" \
  --jq .body
