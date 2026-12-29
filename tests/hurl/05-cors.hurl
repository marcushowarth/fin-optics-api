# The production front end is allowed to call the API
OPTIONS {{host}}/api/projection
Origin: https://optics.howarth.eu
Access-Control-Request-Method: POST
HTTP 200
[Asserts]
header "Access-Control-Allow-Origin" == "https://optics.howarth.eu"
