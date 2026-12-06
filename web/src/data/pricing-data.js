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
            "currency": "RUB"
          },
          {
            "amountMinor": 5400,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "sixMonth",
        "prices": [
          {
            "amountMinor": 224900,
            "currency": "RUB"
          },
          {
            "amountMinor": 2800,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "monthly",
        "prices": [
          {
            "amountMinor": 39900,
            "currency": "RUB"
          },
          {
            "amountMinor": 500,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "weekly",
        "prices": [
          {
            "amountMinor": 14900,
            "currency": "RUB"
          },
          {
            "amountMinor": 200,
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
            "currency": "RUB"
          },
          {
            "amountMinor": 10800,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "sixMonth",
        "prices": [
          {
            "amountMinor": 454900,
            "currency": "RUB"
          },
          {
            "amountMinor": 5700,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "monthly",
        "prices": [
          {
            "amountMinor": 79900,
            "currency": "RUB"
          },
          {
            "amountMinor": 1000,
            "currency": "USD"
          }
        ]
      },
      {
        "period": "weekly",
        "prices": [
          {
            "amountMinor": 24900,
            "currency": "RUB"
          },
          {
            "amountMinor": 300,
            "currency": "USD"
          }
        ]
      }
    ]
  }
];
