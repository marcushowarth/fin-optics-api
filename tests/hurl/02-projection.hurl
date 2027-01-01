# A one-off event moves cash in its month
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 5000,
  "items": [
    {
      "type": "event",
      "name": "ev",
      "description": "",
      "date": "2026-03",
      "amount": 50000
    }
  ],
  "scenarios": []
}
HTTP 200
[Asserts]
jsonpath "$.nominal.cashPosition['2026-02']" == 5000
jsonpath "$.nominal.cashPosition['2026-03']" == 55000
jsonpath "$.nominal.warnings" count == 0
jsonpath "$.realTerms" == null

# Negative cash is flagged, not rejected
POST {{host}}/api/projection
Content-Type: application/json
{
  "from": "2026-01",
  "to": "2026-08",
  "base": "2026-01",
  "startingCash": 5000,
  "items": [
    {
      "type": "event",
      "name": "ev",
      "description": "",
      "date": "2026-03",
      "amount": -6000
    }
  ],
  "scenarios": []
}
HTTP 200
[Asserts]
jsonpath "$.nominal.warnings[0].month" == "2026-03"
jsonpath "$.nominal.warnings[0].cashPosition" == -1000

# Real-terms series per scenario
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
      "name": "isa",
      "description": "",
      "start": "2026-01",
      "startValue": 1000,
      "annualGrowthRate": 0
    }
  ],
  "scenarios": [
    {
      "name": "low",
      "annualRate": 0.02
    },
    {
      "name": "high",
      "annualRate": 0.06
    }
  ]
}
HTTP 200
[Asserts]
jsonpath "$.realTerms.base" == "2026-01"
jsonpath "$.realTerms.netWorth.low" exists
jsonpath "$.realTerms.netWorth.high" exists
