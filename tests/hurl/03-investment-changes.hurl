# No changes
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
      "annualGrowthRate": 0
    }
  ],
  "scenarios": []
}
HTTP 200
[Asserts]
jsonpath "$.nominal.itemPositions.sipp['2026-08']" == 100000
jsonpath "$.nominal.itemFlows.sipp" not exists

# Sale to cash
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
          "amount": 30000
        }
      ]
    }
  ],
  "scenarios": []
}
HTTP 200
[Asserts]
jsonpath "$.nominal.itemPositions.sipp['2026-04']" == 70000
jsonpath "$.nominal.itemFlows.sipp['2026-03']" == 30000
jsonpath "$.nominal.cashPosition['2026-04']" == 30000

# Percentage sale into another investment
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
          "percent": 25,
          "target": "cash"
        }
      ]
    },
    {
      "type": "investment",
      "name": "cash",
      "description": "",
      "start": "2026-01",
      "startValue": 0,
      "annualGrowthRate": 0
    }
  ],
  "scenarios": []
}
HTTP 200
[Asserts]
jsonpath "$.nominal.itemPositions.sipp['2026-04']" == 75000
jsonpath "$.nominal.itemPositions.cash['2026-04']" == 25000
jsonpath "$.nominal.cashPosition['2026-04']" == 0
