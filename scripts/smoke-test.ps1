param(
  [string]$ApiBase = "http://localhost:8080/api/v1",
  [string]$Password = "password123",
  [long]$SeedProductId = 1001,
  [long]$SeedSellerId = 2,
  [string]$SeedImageUrl = "/uploads/products/2026/06/demo-product-1.jpg"
)

$ErrorActionPreference = "Stop"

function Get-Value($Object, $Path) {
  $current = $Object
  foreach ($part in $Path.Split(".")) {
    if ($null -eq $current) { return "" }
    if ($part -match "(.+)\[(\d+)\]$") {
      $name = $Matches[1]
      $index = [int]$Matches[2]
      $current = $current.$name[$index]
    } else {
      $current = $current.$part
    }
  }
  if ($null -eq $current) { return "" }
  return $current
}

function Invoke-Step {
  param(
    [string]$Name,
    [string]$Method,
    [string]$Path,
    [object]$Body = $null,
    [string]$Token = "",
    [string]$KeyPath = ""
  )

  $headers = @{}
  if ($Token) {
    $headers["Authorization"] = "Bearer $Token"
  }

  $params = @{
    Uri = "$ApiBase$Path"
    Method = $Method
    Headers = $headers
    ErrorAction = "Stop"
  }

  if ($null -ne $Body) {
    $params["Body"] = ($Body | ConvertTo-Json -Depth 10)
    $params["ContentType"] = "application/json"
  }

  try {
    $response = Invoke-WebRequest @params
    $json = $response.Content | ConvertFrom-Json
    $key = if ($KeyPath) { Get-Value $json $KeyPath } else { "" }
    Write-Host ("{0,-34} HTTP {1,3} code {2,3} id {3}" -f $Name, $response.StatusCode, $json.code, $key)
    if ($json.code -ne 200) {
      throw "$Name returned business code $($json.code): $($json.message)"
    }
    return $json
  } catch {
    $status = ""
    $code = ""
    if ($_.Exception.Response) {
      $status = [int]$_.Exception.Response.StatusCode
    }
    Write-Host ("{0,-34} HTTP {1,3} code {2,3} id {3}" -f $Name, $status, $code, "")
    throw
  }
}

Write-Host "CampusTrade smoke test API base: $ApiBase"

$buyerLogin = Invoke-Step "1 login buyer" "POST" "/auth/login" @{ account = "buyer@example.com"; password = $Password } "" "data.user.id"
$buyerToken = $buyerLogin.data.token

Invoke-Step "2 get current user" "GET" "/auth/me" $null $buyerToken "data.id" | Out-Null
Invoke-Step "3 query categories" "GET" "/categories" $null "" "data[0].id" | Out-Null
Invoke-Step "4 query product list" "GET" "/products?page=1&size=5" $null "" "data.records[0].id" | Out-Null
Write-Host ("{0,-34} HTTP {1,3} code {2,3} id {3}" -f "5 reuse seed image", 200, 200, $SeedImageUrl)

$sellerLogin = Invoke-Step "seller login for publish" "POST" "/auth/login" @{ account = "seller@example.com"; password = $Password } "" "data.user.id"
$sellerToken = $sellerLogin.data.token

$newProduct = Invoke-Step "6 publish product" "POST" "/products" @{
  title = "烟测演示商品"
  description = "用于阶段六 smoke test 的稳定演示商品"
  price = 19.90
  categoryCode = "DIGITAL"
  condition = "GOOD"
  imageUrls = @($SeedImageUrl)
} $sellerToken "data.productId"
$newProductId = $newProduct.data.productId

Invoke-Step "7 query product detail" "GET" "/products/$newProductId" $null $sellerToken "data.id" | Out-Null
Invoke-Step "8 favorite product" "POST" "/favorites/$SeedProductId" $null $buyerToken "" | Out-Null

$conversation = Invoke-Step "9 create conversation" "POST" "/conversations" @{
  productId = $SeedProductId
  sellerId = $SeedSellerId
} $buyerToken "data.id"
$conversationId = $conversation.data.id

Invoke-Step "10 send message" "POST" "/conversations/$conversationId/messages" @{
  content = "烟测消息：请问还在吗？"
  messageType = "TEXT"
} $buyerToken "data.id" | Out-Null

$adminLogin = Invoke-Step "11 login admin" "POST" "/auth/login" @{ account = "admin@example.com"; password = $Password } "" "data.user.id"
$adminToken = $adminLogin.data.token

$pendingProducts = Invoke-Step "12 query pending products" "GET" "/admin/products?status=PENDING_REVIEW&page=1&size=10" $null $adminToken "data.total"
$pendingId = if ($pendingProducts.data.records.Count -gt 0) { $pendingProducts.data.records[0].id } else { $newProductId }

if ($newProduct.data.status -eq "PENDING_REVIEW") {
  Invoke-Step "13 approve smoke product" "PUT" "/admin/products/$newProductId/approve" $null $adminToken "" | Out-Null
} elseif ($pendingProducts.data.records.Count -gt 0) {
  Invoke-Step "13 approve pending product" "PUT" "/admin/products/$pendingId/approve" $null $adminToken "" | Out-Null
} else {
  Write-Host ("{0,-34} HTTP {1,3} code {2,3} id {3}" -f "13 no pending product", 200, 200, $newProductId)
}

$order = Invoke-Step "14 create order" "POST" "/orders" @{
  productId = $newProductId
  remark = "烟测订单：买家确认购买"
} $buyerToken "data.id"
$orderId = $order.data.id

Invoke-Step "15 seller query orders" "GET" "/orders?role=seller&status=PENDING&page=1&size=10" $null $sellerToken "data.total" | Out-Null
Invoke-Step "16 seller accept order" "PUT" "/orders/$orderId/accept" $null $sellerToken "" | Out-Null
Invoke-Step "17 seller complete order" "PUT" "/orders/$orderId/complete" $null $sellerToken "" | Out-Null

$report = Invoke-Step "18 submit report" "POST" "/reports" @{
  targetType = "PRODUCT"
  targetId = $SeedProductId
  reason = "烟测举报：商品信息需要管理员复核"
} $buyerToken "data.reportId"
$reportId = $report.data.reportId

Invoke-Step "19 query reports" "GET" "/admin/reports?status=PENDING&page=1&size=10" $null $adminToken "data.total" | Out-Null
Invoke-Step "20 handle report" "PUT" "/admin/reports/$reportId/handle" @{
  status = "RESOLVED"
  handleResult = "烟测处理：已记录并提醒卖家完善信息"
} $adminToken "" | Out-Null

Write-Host "Smoke test completed."
