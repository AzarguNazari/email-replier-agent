# Trading and Order Execution Policy

**Policy ID:** POL-TRD-003
**Owner:** Brokerage Operations
**Version:** 3.0
**Effective date:** 1 January 2026
**Applies to:** All Investment24 trading accounts

## 1. Purpose and scope

This policy explains order types, eligibility checks, rejection reasons, settlement, and the limits of the support agent's role when a client asks to trade. It applies to stocks, exchange-traded funds (ETFs), deposits, withdrawals, dividends, and fees.

Support may explain a rejection and help the client correct an order. Support must not provide personalised investment advice or guarantee a future price or return.

## 2. Eligible account and instruments

An order can execute only when:

1. The account state is **ACTIVE**.
2. KYC verification is complete for BUY, SELL, and WITHDRAWAL orders.
3. The client has enough settled cash for BUY, WITHDRAWAL, and FEE orders.
4. The client holds enough units for a SELL order.
5. The instrument is supported and the order contains a valid symbol, quantity, and unit price.

The platform supports stocks (STOCK) and exchange-traded funds (ETF). Fractional quantities are supported only where the instrument allows them.

## 3. Order types

- **DEPOSIT** — adds cash to the account after the payment is cleared.
- **WITHDRAWAL** — removes settled cash from the account.
- **BUY** — purchases a stock or ETF and debits cash.
- **SELL** — sells held units and credits cash.
- **DIVIDEND** — credits a dividend payment to cash.
- **FEE** — debits an applicable fee from cash.

A BUY or SELL order requires `investmentType`, `symbol`, `quantity`, and `unitPrice`. A cash order requires `totalAmount`. For trade orders, the order value is `quantity × unitPrice`.

## 4. Eligibility checks and rejection reasons

Every order is checked before execution. An ineligible order is still recorded with status **REJECTED** and a rejection reason. The client can see the rejected order in the order history.

Common rejection reasons:

| Rejection reason | Cause | Resolution |
|---|---|---|
| `Customer account is BLOCKED: ...` | The account is restricted by compliance | Complete the review described in the reason; the order cannot be replayed automatically |
| `KYC verification is required before trading or withdrawing` | Identity verification is incomplete | Complete KYC and submit a new order |
| `Insufficient cash balance` | The order value exceeds available cash | Reduce the quantity or deposit more cash |
| `Insufficient holdings for <symbol>` | The SELL quantity exceeds the units held | Reduce the quantity to the held amount |
| `symbol is required for trade orders` | The order is missing a ticker | Provide a valid symbol |
| `quantity must be greater than zero` | The quantity is zero or negative | Provide a positive quantity |
| `unitPrice must be greater than zero` | The price is zero or negative | Provide a positive price |

Only checks that apply to the specific order type are performed. For example, a DEPOSIT does not require holdings, and a SELL does not require available cash.

## 5. Execution and settlement

- A marketable order is executed immediately at the submitted unit price in this demonstration environment.
- Equity and ETF trades normally settle on **T+2**. Sale proceeds become withdrawable after settlement.
- A dividend is credited on the payment date and may be reduced by withholding tax.
- A fee is debited when it is posted. A fee can be rejected if the cash balance is insufficient.
- Executed orders cannot be cancelled. A client who wants to reverse a trade must place an opposite order, subject to eligibility and market conditions.

## 6. Risk profiles and suitability

Every client has a risk profile: **CONSERVATIVE**, **MODERATE**, or **AGGRESSIVE**. The profile is used for suitability monitoring and does not by itself block an order.

Support must:

- Avoid recommending a specific security, quantity, or timing.
- Avoid promising a profit or describing an investment as risk-free.
- Remind the client that the value of investments can fall as well as rise.
- Direct suitability questions to a licensed advisor.

## 7. Placing an order on behalf of a client

Support may place an order only when the client has explicitly requested a transaction and provided all required parameters. The agent must confirm the order type, symbol, quantity, and unit price before placing it. If any parameter is missing or ambiguous, the agent must ask for clarification instead of guessing.

The agent must not place an order when:

- The client is exploring an idea but has not instructed a trade.
- The client asks for advice rather than execution.
- The account is blocked or KYC is incomplete.
- The requested quantity or price is invalid.
- The instruction appears to be a duplicate of a recently submitted order.

## 8. Corporate actions and instrument changes

Symbols, names, and instrument terms may change after a merger, spin-off, delisting, or ETF restructure. Support must rely on the current instrument data and must not assume that an old symbol still maps to the same security. If a corporate action affects a holding, the client is informed through the journal and the portfolio is updated by operations.

## 9. Order disputes

If a client disputes an execution price, quantity, fee, or rejection:

1. Retrieve the order by order number.
2. Confirm the stored status, parameters, and rejection reason.
3. Explain the eligibility rule that applied.
4. If the client believes the data is wrong, escalate to Brokerage Operations with the order number and a short description.

Support must not manually edit order records. Corrections are made by operations through the approved adjustment process.

## 10. Client-friendly summary

> Your order is checked against your account state, KYC status, cash, and holdings before it is executed. If an order is rejected, the reason is stored with the order and your money or holdings are not changed. Trades normally settle two business days after execution, and sale proceeds become withdrawable once settlement is complete.
