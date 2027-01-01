# Waits for the app to start, then checks health and version
GET {{host}}/q/health
[Options]
retry: 30
retry-interval: 1000
HTTP 200
[Asserts]
jsonpath "$.status" == "UP"

GET {{host}}/api/version
HTTP 200
[Asserts]
jsonpath "$.version" isString
jsonpath "$.gitSha" isString
jsonpath "$.builtAt" isString
duration < 2000
