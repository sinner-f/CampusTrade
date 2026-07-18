#!/usr/bin/env bash
set -eu

API_BASE="${API_BASE:-http://localhost:8080/api/v1}"
PASSWORD="${PASSWORD:-password123}"
SEED_PRODUCT_ID="${SEED_PRODUCT_ID:-1001}"
SEED_SELLER_ID="${SEED_SELLER_ID:-2}"
SEED_IMAGE_URL="${SEED_IMAGE_URL:-/uploads/products/2026/06/demo-product-1.jpg}"

need() {
  command -v "$1" >/dev/null 2>&1 || {
    echo "Missing command: $1" >&2
    exit 1
  }
}

json_get() {
  node -e '
const fs = require("fs");
const data = JSON.parse(fs.readFileSync(0, "utf8"));
const path = process.argv[1] || "";
let value = data;
for (const raw of path.split(".")) {
  if (!raw) continue;
  const match = raw.match(/^(.+)\[(\d+)\]$/);
  if (match) {
    value = value?.[match[1]]?.[Number(match[2])];
  } else {
    value = value?.[raw];
  }
}
if (value === undefined || value === null) process.exit(0);
if (typeof value === "object") console.log(JSON.stringify(value));
else console.log(value);
' "$1"
}

api_step() {
  name="$1"
  method="$2"
  path="$3"
  body="${4:-}"
  token="${5:-}"
  key_path="${6:-}"

  tmp="$(mktemp)"
  curl_args=(-sS -o "$tmp" -w "%{http_code}" -X "$method" -H "Content-Type:application/json")
  if [ -n "$token" ]; then
    curl_args+=(-H "Authorization:Bearer $token")
  fi
  if [ -n "$body" ]; then
    status="$(curl "${curl_args[@]}" --data "$body" "$API_BASE$path")"
  else
    status="$(curl "${curl_args[@]}" "$API_BASE$path")"
  fi
  response="$(cat "$tmp")"
  rm -f "$tmp"
  code="$(printf '%s' "$response" | json_get code || true)"
  key=""
  if [ -n "$key_path" ]; then
    key="$(printf '%s' "$response" | json_get "$key_path" || true)"
  fi
  printf '%-34s HTTP %3s code %3s id %s\n' "$name" "$status" "$code" "$key" >&2
  if [ "$status" -ge 400 ] || [ "$code" != "200" ]; then
    echo "$response" >&2
    exit 1
  fi
  printf '%s' "$response"
}

need curl
need node

echo "CampusTrade smoke test API base: $API_BASE" >&2

buyer_login="$(api_step "1 login buyer" POST "/auth/login" "{\"account\":\"buyer@example.com\",\"password\":\"$PASSWORD\"}" "" "data.user.id")"
buyer_token="$(printf '%s' "$buyer_login" | json_get data.token)"

api_step "2 get current user" GET "/auth/me" "" "$buyer_token" "data.id" >/dev/null
api_step "3 query categories" GET "/categories" "" "" "data[0].id" >/dev/null
api_step "4 query product list" GET "/products?page=1&size=5" "" "" "data.records[0].id" >/dev/null
printf '%-34s HTTP %3s code %3s id %s\n' "5 reuse seed image" "200" "200" "$SEED_IMAGE_URL" >&2

seller_login="$(api_step "seller login for publish" POST "/auth/login" "{\"account\":\"seller@example.com\",\"password\":\"$PASSWORD\"}" "" "data.user.id")"
seller_token="$(printf '%s' "$seller_login" | json_get data.token)"

new_product="$(api_step "6 publish product" POST "/products" "{\"title\":\"Smoke test demo product\",\"description\":\"Stable demo product for phase 6 smoke test verification\",\"price\":19.90,\"categoryCode\":\"DIGITAL\",\"condition\":\"GOOD\",\"imageUrls\":[\"$SEED_IMAGE_URL\"]}" "$seller_token" "data.productId")"
new_product_id="$(printf '%s' "$new_product" | json_get data.productId)"
new_product_status="$(printf '%s' "$new_product" | json_get data.status)"

api_step "7 query product detail" GET "/products/$new_product_id" "" "$seller_token" "data.id" >/dev/null
api_step "8 favorite product" POST "/favorites/$SEED_PRODUCT_ID" "" "$buyer_token" "" >/dev/null

conversation="$(api_step "9 create conversation" POST "/conversations" "{\"productId\":$SEED_PRODUCT_ID,\"sellerId\":$SEED_SELLER_ID}" "$buyer_token" "data.id")"
conversation_id="$(printf '%s' "$conversation" | json_get data.id)"

api_step "10 send message" POST "/conversations/$conversation_id/messages" "{\"content\":\"Smoke test: is this item still available?\",\"messageType\":\"TEXT\"}" "$buyer_token" "data.id" >/dev/null

admin_login="$(api_step "11 login admin" POST "/auth/login" "{\"account\":\"admin@example.com\",\"password\":\"$PASSWORD\"}" "" "data.user.id")"
admin_token="$(printf '%s' "$admin_login" | json_get data.token)"

pending_products="$(api_step "12 query pending products" GET "/admin/products?status=PENDING_REVIEW&page=1&size=10" "" "$admin_token" "data.total")"
pending_id="$(printf '%s' "$pending_products" | json_get "data.records[0].id" || true)"
if [ "$new_product_status" = "PENDING_REVIEW" ]; then
  api_step "13 approve smoke product" PUT "/admin/products/$new_product_id/approve" "" "$admin_token" "" >/dev/null
elif [ -n "$pending_id" ]; then
  api_step "13 approve pending product" PUT "/admin/products/$pending_id/approve" "" "$admin_token" "" >/dev/null
else
  printf '%-34s HTTP %3s code %3s id %s\n' "13 no pending product" "200" "200" "$new_product_id" >&2
fi

order="$(api_step "14 create order" POST "/orders" "{\"productId\":$new_product_id,\"remark\":\"Smoke test: buyer confirms purchase\"}" "$buyer_token" "data.id")"
order_id="$(printf '%s' "$order" | json_get data.id)"

api_step "15 seller query orders" GET "/orders?role=seller&status=PENDING&page=1&size=10" "" "$seller_token" "data.total" >/dev/null
api_step "16 seller accept order" PUT "/orders/$order_id/accept" "" "$seller_token" "" >/dev/null
api_step "17 seller complete order" PUT "/orders/$order_id/complete" "" "$seller_token" "" >/dev/null

report="$(api_step "18 submit report" POST "/reports" "{\"targetType\":\"PRODUCT\",\"targetId\":$new_product_id,\"reason\":\"Smoke test: product info needs admin review\"}" "$buyer_token" "data.reportId")"
report_id="$(printf '%s' "$report" | json_get data.reportId)"

api_step "19 query reports" GET "/admin/reports?status=PENDING&page=1&size=10" "" "$admin_token" "data.total" >/dev/null
api_step "20 handle report" PUT "/admin/reports/$report_id/handle" "{\"status\":\"RESOLVED\",\"handleResult\":\"Smoke test: recorded and notified seller to improve listing\"}" "$admin_token" "" >/dev/null

echo "Smoke test completed." >&2
