# Account Verification and KYC Policy

**Policy ID:** POL-KYC-001
**Owner:** Compliance and Client Onboarding
**Version:** 2.1
**Effective date:** 1 January 2026
**Applies to:** All Investment24 retail and professional clients

## 1. Purpose and scope

This policy explains how Investment24 verifies client identity, assesses source of funds, and manages restricted accounts. It applies to every account before trading or withdrawing and to every review triggered after onboarding.

The support agent must apply this policy together with the Withdrawals and Cash Policy and the Trading and Order Execution Policy.

## 2. Account states

Every client account is in one of the following states:

- **ACTIVE** — the client may deposit, withdraw, buy, sell, and receive dividends.
- **BLOCKED** — new orders are not accepted. The account is restricted until the review is complete.
- **DELETED** — the account is closed and no orders are accepted.

A blocked account can still be viewed by support. The agent must never tell a client that a blocked account is fully operational.

## 3. Identity verification (KYC)

Before a client can trade or withdraw, Investment24 must verify:

1. Full legal name and date of birth.
2. Residential address.
3. A valid government-issued identity document.
4. A selfie or liveness check that matches the identity document.
5. Tax residency and, where relevant, a tax identification number.

Verification is normally completed within one business day after all documents are received. If the documents are incomplete, unreadable, expired, or inconsistent, the case is returned to the client with a clear list of what is missing.

A client who has not completed KYC may still deposit cash, but BUY, SELL, and WITHDRAWAL orders are rejected with the message:

> KYC verification is required before trading or withdrawing

## 4. Source-of-funds review

A source-of-funds review is required when:

- A deposit is unusually large compared with the client's known profile.
- The client's activity is inconsistent with the declared occupation, income, or investment objective.
- The client appears on a sanctions, politically exposed person (PEP), or adverse-media list.
- Funds arrive from a country or institution that presents a higher financial-crime risk.
- A client disputes ownership of a deposit or requests a withdrawal to an unrelated third party.
- Compliance selects the account for a periodic or event-driven review.

Acceptable evidence includes recent bank statements, salary slips, tax returns, sale contracts, company financial statements, inheritance documents, and a signed explanation of the funds' origin. Documents must be current, legible, and consistent with the client's profile.

The review is normally completed within three to five business days after complete evidence is received. Complex cases may take longer; support must give the client a realistic expectation rather than promising same-day clearance.

## 5. Blocked accounts

When an account is blocked, the restriction reason is stored on the account (for example, `Pending source-of-funds verification`). All new BUY, SELL, DEPOSIT, WITHDRAWAL, DIVIDEND, and FEE orders are rejected while the block is active. The rejection message follows this pattern:

> Customer account is BLOCKED: Pending source-of-funds verification

Support must explain:

- Why the account is blocked, using the reason stored on the account.
- Which documents or actions are required.
- That the client does not need to open a new account.
- That previously executed orders and existing holdings are unaffected.

The agent must not promise a specific unblock date unless compliance has already recorded one.

## 6. Reactivation

An account is returned to ACTIVE only when compliance confirms that:

1. The requested evidence has been received and accepted.
2. Sanctions and PEP screening has been cleared.
3. The source-of-funds explanation is consistent with the account activity.
4. No other regulatory hold applies.

After reactivation, the client may resume trading and withdrawals. If a withdrawal was rejected while the account was blocked, the client must submit a new withdrawal request; rejected orders are not automatically replayed.

## 7. Escalation

Escalate to the Compliance queue when:

- The client cannot provide the requested evidence.
- The client disputes the block or requests a manual exception.
- The evidence suggests fraud, money laundering, sanctions exposure, or a third-party payment.
- The client asks for legal or regulatory guidance.

The agent must record an internal note with the customer number, the reason for escalation, and a short summary of the evidence already collected.

## 8. Record keeping and communication

All client messages, outbound replies, and internal escalation notes must be recorded in the customer journal. Identity documents must never be pasted into an email reply or a chat message. Support may confirm that a document was received, but must not repeat sensitive document numbers or full addresses.

## 9. Client-friendly summary

> To keep your account safe and compliant, we sometimes need to verify your identity or the origin of your funds. While a review is open, your account is restricted and new orders are not accepted. Once the requested documents are approved, we reactivate the account and you can submit a new order.
