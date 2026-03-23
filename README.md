# options-engine 1.0.1 (Hawk Crest Trading)

Dual-style options analytics (European BSM + American CRR) with IV solver and Greeks.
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
