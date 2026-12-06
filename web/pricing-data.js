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
        "amountMinor": 429900,
        "currency": "RUB"
      },
      {
        "period": "sixMonth",
        "amountMinor": 224900,
        "currency": "RUB"
      },
      {
        "period": "monthly",
        "amountMinor": 39900,
        "currency": "RUB"
      },
      {
        "period": "weekly",
        "amountMinor": 14900,
        "currency": "RUB"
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
        "amountMinor": 859900,
        "currency": "RUB"
      },
      {
        "period": "sixMonth",
        "amountMinor": 454900,
        "currency": "RUB"
      },
      {
        "period": "monthly",
        "amountMinor": 79900,
        "currency": "RUB"
      },
      {
        "period": "weekly",
        "amountMinor": 24900,
        "currency": "RUB"
      }
    ]
  }
];
