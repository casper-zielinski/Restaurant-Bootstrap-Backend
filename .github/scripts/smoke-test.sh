#!/usr/bin/env bash
# Smoke-Test gegen den laufenden Artefakt-Container (docker-compose.test.yml).
# Prüft: Health-Endpoint, Anlegen einer Reservierung, Abruf über das userId-Cookie.
set -euo pipefail

BASE_URL="http://localhost:8081/api/v1"
COOKIE_JAR="$(mktemp)"
trap 'rm -f "$COOKIE_JAR"' EXIT

echo "==> Health-Check"
curl -sf "$BASE_URL/health" | grep -qi "OK"
echo "OK: /health antwortet"

START_TIME="$(date -u -d '+1 day' +"%Y-%m-%dT%H:%M:%S")"
END_TIME="$(date -u -d '+1 day 1 hour' +"%Y-%m-%dT%H:%M:%S")"
RES_DATE="$(date -u -d '+1 day' +"%Y-%m-%d")"

echo "==> Reservierung anlegen"
CREATE_RESPONSE="$(curl -sf -c "$COOKIE_JAR" -X POST "$BASE_URL/reservations" \
  -H "Content-Type: application/json" \
  -d "{\"guestName\":\"CI Smoke Test\",\"guestPhone\":\"+43 660 0000000\",\"date\":\"$RES_DATE\",\"startTime\":\"$START_TIME\",\"endTime\":\"$END_TIME\",\"price\":10,\"tableNumbers\":[1]}")"

echo "$CREATE_RESPONSE" | grep -q '"success":true'
echo "OK: Reservierung angelegt"

echo "==> Eigene Reservierungen abrufen (Cookie-Zuordnung)"
LIST_RESPONSE="$(curl -sf -b "$COOKIE_JAR" "$BASE_URL/reservations")"
echo "$LIST_RESPONSE" | grep -q '"success":true'
echo "OK: Abruf über userId-Cookie funktioniert"

echo "Smoke-Test erfolgreich."
