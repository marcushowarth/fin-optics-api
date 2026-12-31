# Both amount and percent
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 0,
  "items": [
    {
      "type": "investment",
      "name": "sipp",
      "description": "",
      "start": "2026-01",
      "startValue": 100000,
      "annualGrowthRate": 0,
      "changes": [
        {
          "kind": "sale",
          "date": "2026-03",
          "amount": 1,
          "percent": 5
        }
      ]
    }
  ],
  "scenarios": []
}
HTTP 400
[Asserts]
jsonpath "$.error" contains "amount or a percentage"

# Unknown sale target
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 0,
  "items": [
    {
      "type": "investment",
      "name": "sipp",
      "description": "",
      "start": "2026-01",
      "startValue": 100000,
      "annualGrowthRate": 0,
      "changes": [
        {
          "kind": "sale",
          "date": "2026-03",
          "amount": 1,
          "target": "nowhere"
        }
      ]
    }
  ],
  "scenarios": []
}
HTTP 400
[Asserts]
jsonpath "$.error" contains "nowhere"

# Bad date
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 0,
  "items": [
    {
      "type": "investment",
      "name": "sipp",
      "description": "",
      "start": "2026-01",
      "startValue": 100000,
      "annualGrowthRate": 0,
      "changes": [
        {
          "kind": "sale",
          "date": "March",
          "amount": 1
        }
      ]
    }
  ],
  "scenarios": []
}
HTTP 400
[Asserts]
jsonpath "$.error" contains "March"

# Loop of sales
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 0,
  "items": [
    {
      "type": "investment",
      "name": "sipp",
      "description": "",
      "start": "2026-01",
      "startValue": 100000,
      "annualGrowthRate": 0,
      "changes": [
        {
          "kind": "sale",
          "date": "2026-03",
          "amount": 1,
          "target": "cash"
        }
      ]
    },
    {
      "type": "investment",
      "name": "cash",
      "description": "",
      "start": "2026-01",
      "startValue": 10,
      "annualGrowthRate": 0,
      "changes": [
        {
          "kind": "sale",
          "date": "2026-02",
          "amount": 1,
          "target": "sipp"
        }
      ]
    }
  ],
  "scenarios": []
}
HTTP 400
[Asserts]
jsonpath "$.error" contains "loop"

# A request with no "from" is a client error, not a server error
POST {{host}}/api/projection
Content-Type: application/json
{
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 0,
  "items": [],
  "scenarios": []
}
HTTP 400
[Asserts]
