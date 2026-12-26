#!/bin/sh
set -eu

root=$(cd "$(dirname "$0")/../.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

real_docker=$(command -v docker || true)
real_gitleaks=${GITLEAKS_BIN:-$(command -v gitleaks || true)}
fixture=$(printf %s q7Zx9Kw2Rv4T n8BjL3mHs6Yc D1pGf5Vk0XtW)
failures=0
output=
status=0

pass() { echo "ok   - $1"; }
fail() {
  echo "FAIL - $1"
  printf '%s\n' "$output" | sed 's/^/       /'
  failures=$((failures + 1))
}

make_bin() {
  mkdir -p "$work/$1"
  for tool in sh env git mktemp rm mkdir cat sed tr dirname id; do
    ln -s "$(command -v "$tool")" "$work/$1/$tool"
  done
}

make_repo() {
  repo="$work/repo-$1"
  git init -q "$repo"
  git -C "$repo" config user.name test
  git -C "$repo" config user.email test@example.com
  git -C "$repo" config commit.gpgsign false
  mkdir "$repo/.githooks"
  cp "$root/.gitleaks.toml" "$repo/"
  cp "$root/.githooks/gitleaks-version" "$repo/.githooks/"
  if [ -f "$root/.githooks/pre-commit" ]; then
    cp -p "$root/.githooks/pre-commit" "$repo/.githooks/"
  fi
  git -C "$repo" add -- .gitleaks.toml .githooks
  git -C "$repo" commit -q -m base
  git -C "$repo" config core.hooksPath .githooks
}

commit() {
  status=0
  output=$(cd "$1" && PATH="$2" git commit -m "$3" 2>&1) || status=$?
}

commits() { git -C "$1" rev-list --count HEAD; }

expect_blocked() {
  before=$(commits "$1")
  commit "$1" "$2" change
  if [ "$status" -ne 0 ] && [ "$(commits "$1")" = "$before" ]; then
    pass "$3"
  else
    fail "$3"
  fi
}

expect_accepted() {
  commit "$1" "$2" change
  if [ "$status" -eq 0 ]; then pass "$3"; else fail "$3"; fi
}

expect_output() {
  case $output in *"$1"*) pass "$2" ;; *) fail "$2" ;; esac
}

expect_no_output() {
  case $output in *"$1"*) fail "$2" ;; *) pass "$2" ;; esac
}

check_scanning() {
  mode=$1
  bin="$work/$2"
  file="some dir/config.txt"
  make_repo "$mode"

  mkdir "$repo/some dir"
  printf 'first line\napi_key = "%s"\n' "$fixture" > "$repo/$file"
  git -C "$repo" add -- "$file"
  expect_blocked "$repo" "$bin" "$mode: blocks a staged secret"
  expect_output "File:        $file" "$mode: shows the file"
  expect_output "Line:        2" "$mode: shows the line"
  expect_no_output "$fixture" "$mode: hides the value"

  echo clean > "$repo/$file"
  expect_blocked "$repo" "$bin" "$mode: scans staged content, not the working copy"

  git -C "$repo" add -- "$file"
  expect_accepted "$repo" "$bin" "$mode: accepts clean content"

  git -C "$repo" rm -q -- "$file"
  expect_accepted "$repo" "$bin" "$mode: accepts a commit that only deletes files"

  worktree="$work/worktree-$mode"
  git -C "$repo" worktree add -q "$worktree" -b "worktree-$mode"
  printf 'api_key = "%s"\n' "$fixture" > "$worktree/config.txt"
  git -C "$worktree" add -- config.txt
  expect_blocked "$worktree" "$bin" "$mode: blocks a secret in a worktree"
  expect_output "File:        config.txt" "$mode: shows the file in a worktree"
}

if [ -n "$real_gitleaks" ]; then
  make_bin bin-installed
  ln -s "$real_gitleaks" "$work/bin-installed/gitleaks"
  check_scanning installed bin-installed
else
  output="set GITLEAKS_BIN or install gitleaks"
  fail "installed: gitleaks not found"
fi

if [ -n "$real_docker" ] && docker info >/dev/null 2>&1; then
  docker pull -q "ghcr.io/gitleaks/gitleaks:v$(cat "$root/.githooks/gitleaks-version")" >/dev/null
  make_bin bin-container
  ln -s "$real_docker" "$work/bin-container/docker"
  check_scanning container bin-container
else
  output="start Docker"
  fail "container: Docker is not running"
fi

make_bin bin-none
make_repo none
echo clean > "$repo/file.txt"
git -C "$repo" add -- file.txt
expect_blocked "$repo" "$work/bin-none" "none: blocks when no scanner is available"
expect_output "Install gitleaks" "none: explains how to fix it"

make_bin bin-stopped
printf '#!/bin/sh\nexit 1\n' > "$work/bin-stopped/docker"
chmod +x "$work/bin-stopped/docker"
expect_blocked "$repo" "$work/bin-stopped" "stopped: blocks when Docker is not running"
expect_output "Install gitleaks" "stopped: explains how to fix it"

make_bin bin-other-version
cat > "$work/bin-other-version/gitleaks" <<'STUB'
#!/bin/sh
[ "$1" = version ] && echo 0.0.0
exit 0
STUB
chmod +x "$work/bin-other-version/gitleaks"
expect_accepted "$repo" "$work/bin-other-version" "version: accepts another installed version"
expect_output "0.0.0" "version: warns about the difference"

echo
if [ "$failures" -gt 0 ]; then
  echo "$failures check(s) failed"
  exit 1
fi
echo "all checks passed"
