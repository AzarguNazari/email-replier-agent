# Withdrawals and Cash Policy

**Policy ID:** POL-WDR-002
**Owner:** Payments and Client Operations
**Version:** 1.8
**Effective date:** 1 January 2026
**Applies to:** All Investment24 client cash accounts

## 1. Purpose and scope

This policy explains when a client can withdraw cash, how available cash is calculated, which fees and timelines apply, and why a withdrawal may be rejected. It applies to EUR accounts and to withdrawals sent in other currencies through an international transfer.

The support agent must always check the client's account state, KYC status, and available cash before explaining the outcome of a withdrawal.

## 2. Eligibility

A withdrawal is accepted only when:

1. The account state is **ACTIVE**.
2. KYC verification is complete.
3. The requested amount is less than or equal to the available cash balance.
4. The withdrawal destination belongs to the account holder. Third-party destinations are not allowed.
5. The account is not subject to a compliance hold, court order, or negative balance.

If the account is BLOCKED, the withdrawal is rejected even when the cash balance is sufficient. The most common blocked-account message is:

> Customer account is BLOCKED: Pending source-of-funds verification

## 3. Available cash

The available cash balance is the settled cash that can be withdrawn now. It is not always the same as the total cash shown in the portfolio.

- **Settled cash** — proceeds from executed sales and cleared deposits. It is withdrawable.
- **Unsettled cash** — proceeds from trades that have not reached settlement. It is shown in the portfolio but is not withdrawable until settlement completes.
- **Reserved cash** — cash reserved for a pending order or a fee. It is not withdrawable until the reservation is released.
- **Pending deposits** — deposits under review or not yet cleared. They are not withdrawable until posted as settled.

Equity sale proceeds normally settle on a T+2 basis. A client who sells shares on Monday can usually withdraw the proceeds from Wednesday, provided no other restriction applies.

## 4. Limits and fees

- The minimum withdrawal is 25 EUR. Smaller amounts remain in the cash account.
- Withdrawals up to 10,000 EUR per business day can normally be processed through standard channels. Larger withdrawals are reviewed by Payments and may require additional verification.
- SEPA transfers in EUR are free of charge.
- International transfers may incur a 15 EUR outgoing fee plus any correspondent-bank charges.
- The receiving bank may deduct its own fees. Investment24 does not control those charges.
- Currency conversion, when required, uses the rate shown at the time the transfer is prepared.

A support agent must not invent a fee that is not in this policy and must not promise that a receiving bank will waive its charges.

## 5. Processing times

- **SEPA EUR transfer:** submitted before 14:00 CET on a business day; normally credited on the next business day.
- **International transfer:** normally two to five business days after approval.
- **Returned transfer:** may take up to ten business days to reappear in the account, depending on the receiving bank.

Weekends and public holidays are not business days. A transfer that leaves Investment24 on Friday may not reach the client until Monday or Tuesday.

## 6. Common rejection reasons and remedies

| Rejection reason | Meaning | What the client should do |
|---|---|---|
| `Customer account is BLOCKED: ...` | The account is restricted by compliance | Complete the KYC or source-of-funds review; do not submit a new withdrawal until the account is ACTIVE |
| `KYC verification is required before trading or withdrawing` | Identity verification is incomplete | Upload the missing identity and address documents |
| `Insufficient cash balance` | The requested amount exceeds available settled cash | Reduce the amount or wait for unsettled proceeds to settle |
| Destination not owned by the client | The bank account does not match the client's verified name | Use a bank account in the client's own name |
| Missing or invalid bank details | IBAN, BIC, or beneficiary information is incomplete | Correct the bank details and resubmit |
| Compliance hold | A legal or regulatory restriction applies | Contact the Compliance team; support cannot override the hold |

A rejected withdrawal is recorded in the order history with status **REJECTED** and the exact reason. It does not automatically execute later. The client must submit a new request after the cause is resolved.

## 7. Deposits and dividends

- Deposits are credited after the payment is received and cleared. A deposit may be reviewed before it becomes available.
- Dividends are credited to cash on the payment date. Withholding tax may be deducted at source.
- A deposit that is reversed by the sending bank is removed from the cash balance. If the cash was already withdrawn, the account may show a negative balance and be restricted.

## 8. Withdrawal instructions and security

Support must never ask a client to send cash, card details, passwords, or one-time codes by email or chat. Withdrawal instructions are accepted only through the authenticated platform. If a client asks to change bank details by email, support must direct the client to the secure verification flow and escalate any suspicious request.

## 9. Escalation

Escalate to Payments when:

- A transfer is marked as sent but has not arrived after the stated processing time.
- A client reports an unauthorized withdrawal.
- The receiving bank returned the funds but the cash balance was not restored.
- A fee or exchange rate is disputed.
- A large or unusual withdrawal requires manual review.

Escalate to Compliance when the destination account, the client's explanation, or the transaction pattern raises a financial-crime concern.

## 10. Client-friendly summary

> You can withdraw settled cash that is available in your account. If your account is ACTIVE and your identity is verified, a SEPA transfer in EUR is normally free and arrives on the next business day. If a withdrawal is rejected, the reason is shown in your order history and the money stays in your account. You can submit a new request once the reason is resolved.
