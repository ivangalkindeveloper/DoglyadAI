export const pricingPlans = [
  {
    "id": "base",
    "requestCountPerDay": 15,
    "features": [],
    "models": [
      "google/medgemma-4b-it",
      "ZJU-AI4H/Hulu-Med-7B"
    ],
    "products": [
      {
        "period": "annual",
        "prices": [
          {
            "amountMinor": 429900,
            "oldAmountMinor": 559900,
            "currency": "RUB"
          },
          {
            "amountMinor": 5400,
            "oldAmountMinor": 7000,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "sixMonth",
        "prices": [
          {
            "amountMinor": 224900,
            "oldAmountMinor": 289900,
            "currency": "RUB"
          },
          {
            "amountMinor": 2800,
            "oldAmountMinor": 3600,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "monthly",
        "prices": [
          {
            "amountMinor": 39900,
            "oldAmountMinor": 49900,
            "currency": "RUB"
          },
          {
            "amountMinor": 500,
            "oldAmountMinor": 700,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "weekly",
        "prices": [
          {
            "amountMinor": 14900,
            "oldAmountMinor": 19900,
            "currency": "RUB"
          },
          {
            "amountMinor": 200,
            "oldAmountMinor": 300,
            "currency": "USD"
          }
        ]
      }
    ]
  },
  {
    "id": "pro",
    "requestCountPerDay": 40,
    "features": [
      "formCompletionViaMicrophone",
      "sendingReportByEmail",
      "settingsAI"
    ],
    "models": [
      "google/medgemma-4b-it",
      "google/medgemma-1.5-4b-it",
      "google/medgemma-27b-it",
      "ZJU-AI4H/Hulu-Med-7B",
      "ZJU-AI4H/Hulu-Med-32B"
    ],
    "products": [
      {
        "period": "annual",
        "prices": [
          {
            "amountMinor": 859900,
            "oldAmountMinor": 1119900,
            "currency": "RUB"
          },
          {
            "amountMinor": 10800,
            "oldAmountMinor": 14000,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "sixMonth",
        "prices": [
          {
            "amountMinor": 454900,
            "oldAmountMinor": 589900,
            "currency": "RUB"
          },
          {
            "amountMinor": 5700,
            "oldAmountMinor": 7400,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "monthly",
        "prices": [
          {
            "amountMinor": 79900,
            "oldAmountMinor": 104900,
            "currency": "RUB"
          },
          {
            "amountMinor": 1000,
            "oldAmountMinor": 1300,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "weekly",
        "prices": [
          {
            "amountMinor": 24900,
            "oldAmountMinor": 29900,
            "currency": "RUB"
          },
          {
            "amountMinor": 300,
            "oldAmountMinor": 400,
            "currency": "USD"
          }
        ]
      }
    ]
  }
];
