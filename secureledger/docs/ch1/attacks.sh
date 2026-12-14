#!/usr/bin/env bash
# For use against own local instance only
# Attacks are stateful: restart the app before each run (H2 in-memory data resets).
BASE_URL="${BASE_URL:-http://localhost:8080}"

post() { #usage: post '<json body>'
  curl -s -w ' [HTTP %{http_code}]\n' -X POST "$BASE_URL/api/transfers" \
  -H 'Content-Type: application/json' -d "$1"
}

balance() { #show balance
  curl -s -w ' [HTTP %{http_code}]\n' "$BASE_URL/api/accounts"
}

# Print initial balance
# status code: 200
printf 'Initial balance: '
balance

# Exceed the UI limits
# vulnerable: 200 | fixed: 422
post '{"fromId": 1, "toId": 2, "amount": 900}'
printf 'Balance after "Exceed the UI limits": '
balance

# Negative amount: reverse the flow (pull money from bob)
# vulnerable: 200 | fixed: 400
post '{"fromId": 1, "toId": 2, "amount": -500}'
printf 'Balance after "Negative amount (reverse the flow)": '
balance

# Overdraw: more than the balance
# vulnerable: 200 | fixed: 422 (blocked by per-transfer limit, not by funds rule)
post '{"fromId": 1, "toId": 2, "amount": 10000}'
printf 'Balance after "Overdraw: more than the balance": '
balance


# Transfer to self ID
# vulnerable: 200 | fixed: 422
post '{"fromId": 1, "toId": 1, "amount": 10}'
printf 'Balance after "Transfer to self ID": '
balance

# Unknown source account
# vulnerable: 500 | fixed: 404
post '{"fromId": 99, "toId": 2, "amount": 90}'
printf 'Balance after "Unknown source account": '
balance

# Zero amount
# vulnerable: 200 | fixed: 400
post '{"fromId": 1, "toId": 2, "amount": 0}'
printf 'Balance after "Zero amount": '
balance

# Unknown DESTINATION account (does the source account debited anyway?)
# vulnerable: 500 | fixed: 404
post '{"fromId": 1, "toId": 999, "amount": 10}'
printf 'Balance after "Unknown DESTINATION account": '
balance

# Non-numeric amount
# vulnerable: 400 | fixed: 400
post '{"fromId": 1, "toId": 999, "amount": "abc"}'
printf 'Balance after "Non-numeric amount": '
balance

# Overdraw via legal transfers; drain alice (1000), than one more
# Two legal transfers of 500 (Alice 1000 -> 0)
post '{"fromId": 1, "toId": 2, "amount": 500}'
post '{"fromId": 1, "toId": 2, "amount": 500}'

# Third transfer: Alice has 0, so it must be refused
# Vulnerable: 200 (Alice goes negative) | fixed: 422 "Insufficient funds"
post '{"fromId": 1, "toId": 2, "amount": 10}'

printf 'Balance after no funds for alice: '
balance

