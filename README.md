# options-engine 1.0.1 (Hawk Crest Trading)

Dual-style options analytics (European BSM + American CRR) with IV solver and Greeks.

Current hybrid American behavior:
- American options use the CRR tree for price and implied volatility
- American option Greeks are produced from European BSM formulas using the resolved sigma

Dividend handling:
- `DividendMode.CONTINUOUS`
  - uses continuous dividend yield `q`
  - ignores any discrete dividend list
- `DividendMode.DISCRETE`
  - uses discrete cash dividend events from `dividends`
  - forces effective `q = 0` internally to avoid double counting

Recommended usage:
- SPX / index-style inputs -> `CONTINUOUS`
- single-name equities with ex-dates inside expiry -> `DISCRETE`

Now supports **date strings** (valuation/expiry) and **discrete cash dividends by ex-date**.

## Build & Run (Backend)
```bash
cd backend
mvn -q spring-boot:run
# server on http://localhost:8080
```

### Example (European, IV from price)
```bash
curl -s http://localhost:8080/api/options/evaluate   -H 'Content-Type: application/json'   -d '{
    "style":"EUROPEAN","right":"CALL",
    "S":5600,"K":5650,"t": null,"r":0.045,"q":0.0,
    "sigma": null, "marketPrice": 18.20,
    "valuationDate":"2025-10-11",
    "expiryDate":"2025-10-25"
  }' | jq
```

### Example (American, IV from price, discrete dividends by date)
```bash
curl -s http://localhost:8080/api/options/evaluate   -H 'Content-Type: application/json'   -d '{
    "style":"AMERICAN","right":"CALL",
    "S":560,"K":550,"t": null,"r":0.045,"q":0.0,
    "sigma": null, "marketPrice": 13.20,
    "valuationDate":"2025-10-11",
    "expiryDate":"2026-01-10",
    "dividends":[
      {"amount":1.54,"exDate":"2025-11-15"},
      {"amount":1.54,"exDate":"2025-12-20"}
    ]
  }' | jq
```

## Frontend (Vue 3 minimal)
```bash
cd frontend
npm install
npm run dev
# http://localhost:5173
```

Notes:
- Time `t` in years **or** use `valuationDate`+`expiryDate` (dates take precedence).
- Rates `r` and `q` are continuous (ccy). Vega is per **1.00** vol unit (not per vol point).
- American engine uses CRR with early exercise + dividend jumps and interpolation.
