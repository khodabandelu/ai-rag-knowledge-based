# Evals

Use these cases to manually test `POST /ask`.

## 1. Vacation Days

Question: `How many vacation days do employees get?`

Expected: Answer mentions 20 paid vacation days and cites `leave-policy.md`.

## 2. Critical Incident Escalation

Question: `How fast should critical incidents be escalated?`

Expected: Answer mentions escalation to on-call backend engineer within 15 minutes and cites `support-guide.md`.

## 3. Supported Currencies

Question: `Which settlement currencies are supported?`

Expected: Answer mentions USD, EUR, GBP, AED, and SGD and cites `faq.md`.

## 4. Refund Limits

Question: `Can a refund exceed the original payment amount?`

Expected: Answer says a refund cannot exceed the original captured amount and cites `support-guide.md`.

## 5. Idempotency

Question: `Does the API support idempotency keys?`

Expected: Answer mentions idempotency keys for payment creation and refund creation and cites `product-overview.md`.

## 6. Unknown Topic

Question: `What is the office WiFi password?`

Expected: Deterministic fallback says the information was not found, returns no sources, and confidence is 0.0.
