$gw = "http://localhost:8000"
$token = (Invoke-RestMethod -Method Post "$gw/auth/login" -ContentType "application/json" -Body '{"email":"test@example.com","password":"Passw0rd123"}').accessToken
$h = @{ Authorization = "Bearer $token" }
$addr = @{street="Street 1";city="Hyderabad";state="Telangana";country="India";zipCode="500001"}

function Order($email, $product) {
  $body = @{ customer=@{firstName="Test";lastName="User";email=$email}; shippingAddress=$addr; billingAddress=$addr; orderItems=@(@{productId=$product;quantity=1}) } | ConvertTo-Json -Depth 5
  try { (Invoke-RestMethod -Method Post "$gw/api/checkout/purchase" -Headers $h -ContentType "application/json" -Body $body).orderTrackingNumber }
  catch { "HTTP " + $_.Exception.Response.StatusCode.value__ }
}
function Status($n) { (Invoke-RestMethod "$gw/api/checkout/status/$n" -Headers $h).status }
function WaitDecided($n) {
  foreach ($i in 1..45) { $s = Status $n; if ($s -ne "PENDING") { break }; Start-Sleep 2 }
  $s
}

"`n=== 1. Payment fails: the saga compensates ==="
$n = Order "fail@example.com" 43
"result: " + (WaitDecided $n)

"`n=== 2. A Kafka consumer is down: the order waits, nothing is lost ==="
docker stop fs-inventory-service | Out-Null
$n = Order "test@example.com" 44
Start-Sleep 5
"while inventory is down: " + (Status $n)
docker start fs-inventory-service | Out-Null
"after restart: " + (WaitDecided $n)

"`n=== 3. Product service is down: the circuit breaker fails fast ==="
docker stop fs-product-service | Out-Null
foreach ($i in 1..6) {
  $sw = [Diagnostics.Stopwatch]::StartNew()
  $res = Order "test@example.com" 45
  "order $i : $res in $($sw.ElapsedMilliseconds) ms"
}
docker start fs-product-service | Out-Null
"waiting for recovery..."
Start-Sleep 60
foreach ($i in 1..4) { "after recovery: " + (Order "test@example.com" 45); Start-Sleep 2 }
