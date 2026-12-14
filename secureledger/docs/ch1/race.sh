#!/usr/bin/env bash

BASE_URL="${BASE_URL:-http://localhost:8080}"

echo "Before: "; curl -s "$BASE_URL/api/accounts"; echo

# 20 parallel transfers of 100 from alice (balance 1000) to bob
seq 20 | xargs -P20 -I{} curl -s -o /dev/null -w '%{http_code}\n ' \
-X POST "$BASE_URL/api/transfers" \
-H 'Content-Type: application/json' \
-d '{"fromId": 1, "toId": 2, "amount": 100}' | sort | uniq -c

echo "After: "; curl -s "$BASE_URL/api/accounts"; echo
