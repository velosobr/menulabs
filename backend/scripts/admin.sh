#!/bin/sh
set -eu

backend=${MENULABS_BACKEND_URL:-http://127.0.0.1:8080}
access_token=
refresh_token=

usage() {
  cat >&2 <<'TEXT'
Usage: admin.sh <command>

  store <link>            Shows the name of a store, and if it is blocked
  block <link> <reason>   Stops a store: FRAUD, ILLEGAL_CONTENT, STOLEN_ACCESS, OWNER_REQUEST or OTHER
  unblock <link>          Lets the store work again
  recovery-link           Sends the link that recovers the access of a person
  change-email            Starts the change of the e-mail of a person who lost the mailbox
  finish-email-change     Finishes it, 3 days later
  cancel-email-change     Cancels it
  operations              Shows the latest operations
  whoami                  Shows the ID of an account, for MENULABS_ADMIN_ACCOUNT_IDS

It asks for your e-mail and password. MENULABS_BACKEND_URL is the address of the backend.
TEXT
  exit 2
}

fail() {
  echo "$1" >&2
  exit 1
}

ask() {
  printf '%s: ' "$1" >&2
  IFS= read -r answer || fail 'Nothing was typed.'
}

ask_password() {
  if [ -t 0 ]; then
    stty -echo
    ask Password
    stty echo
    echo >&2
  else
    ask Password
  fi
}

# Everything secret goes through the standard input, because the arguments of a program are visible to others.
send() {
  method=$1
  path=$2
  body=${3-}
  answer=$(
    {
      if [ -n "$access_token" ]; then
        printf 'header = "Authorization: Bearer %s"\n' "$access_token"
      fi
      if [ -n "$body" ]; then
        printf 'header = "Content-Type: application/json"\ndata = %s\n' "$(printf '%s' "$body" | jq --raw-input .)"
      fi
    } | curl --disable --silent --show-error --max-time 30 --noproxy 127.0.0.1,localhost --config - \
      --request "$method" --write-out '\n%{http_code}' "$backend$path"
  ) || fail "The backend did not answer at $backend."
  status=$(printf '%s\n' "$answer" | tail -n 1)
  content=$(printf '%s\n' "$answer" | sed '$d')
  case $status in
    2??) ;;
    *) fail "Refused: $status $(printf '%s' "$content" | jq --raw-output '.code // empty' 2>/dev/null)" ;;
  esac
}

leave() {
  code=$?
  trap - EXIT
  [ ! -t 0 ] || stty echo
  if [ -n "$refresh_token" ]; then
    (send POST /auth/sign-out "$(printf '%s' "$refresh_token" | jq --raw-input --compact-output '{refreshToken: .}')") || true
  fi
  exit "$code"
}

sign_in() {
  ask 'Your e-mail'
  email=$answer
  ask_password
  send POST /auth/sessions "$(printf '%s\n%s\n' "$email" "$answer" |
    jq --null-input --raw-input --compact-output '[inputs] | {email: .[0], password: .[1]}')"
  access_token=$(printf '%s' "$content" | jq --raw-output .accessToken)
  refresh_token=$(printf '%s' "$content" | jq --raw-output .refreshToken)
}

email_body() {
  printf '%s' "$answer" | jq --raw-input --compact-output '{email: .}'
}

case $backend in
  https://* | http://127.0.0.1:* | http://localhost:*) ;;
  *) fail 'Use https, or an address of this computer, so that the password does not travel in clear text.' ;;
esac
for tool in curl jq; do
  command -v "$tool" >/dev/null || fail "Install $tool."
done

command=${1-}
case $command in
  whoami | recovery-link | change-email | finish-email-change | cancel-email-change | operations) [ $# -eq 1 ] || usage ;;
  store | unblock) [ $# -eq 2 ] || usage ;;
  block) [ $# -eq 3 ] || usage ;;
  *) usage ;;
esac

# Accepts the whole address of the store, as it comes in a complaint.
link=${2-}
link=${link%/}
link=${link##*/}
case $link in
  *[!a-z0-9-]*) fail 'The link of a store has only a-z, 0-9 and hyphens.' ;;
esac

trap leave EXIT
trap 'exit 130' INT TERM
sign_in

case $command in
  whoami)
    send GET /account
    printf '%s' "$content" | jq '{id}'
    ;;
  store)
    send GET "/admin/stores/$link"
    printf '%s' "$content" | jq .
    ;;
  block)
    send POST "/admin/stores/$link/block" "$(printf '%s' "$3" | jq --raw-input --compact-output '{reason: .}')"
    echo "Done. $link is blocked, and its owners receive an e-mail."
    ;;
  unblock)
    send POST "/admin/stores/$link/unblock"
    echo "Done. $link works again, and its owners receive an e-mail."
    ;;
  recovery-link)
    ask 'E-mail of the person'
    send POST /admin/recovery-links "$(email_body)"
    echo 'Done. The link goes to the mailbox of the person.'
    ;;
  change-email)
    ask 'Current e-mail of the person'
    current=$answer
    ask 'New e-mail'
    new=$answer
    ask 'New e-mail again'
    [ "$new" = "$answer" ] || fail 'The new e-mails are different. Nothing changed.'
    send POST /admin/email-changes "$(printf '%s\n%s\n' "$current" "$new" |
      jq --null-input --raw-input --compact-output '[inputs] | {email: .[0], newEmail: .[1]}')"
    echo 'Done. The current address was warned. Finish the change after 3 days.'
    ;;
  finish-email-change)
    ask 'Current e-mail of the person'
    send POST /admin/email-changes/finish "$(email_body)"
    echo 'Done. A recovery link goes to the new address.'
    ;;
  cancel-email-change)
    ask 'Current e-mail of the person'
    send POST /admin/email-changes/cancel "$(email_body)"
    echo 'Done. The e-mail stays the same.'
    ;;
  operations)
    send GET /admin/operations
    printf '%s' "$content" | jq --raw-output '.operations[] | [
      .performedAt, .type, (if .storeId then "store \(.storeId)" else "account \(.accountId)" end), .reason // "-", "by \(.administratorId)"
    ] | @tsv'
    ;;
esac
