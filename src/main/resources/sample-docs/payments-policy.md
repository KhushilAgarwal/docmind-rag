# Payments Release Policy

## Maker-checker approval
Every outgoing payment needs two people. The maker creates the payment and the checker approves it.
The same person can never be both maker and checker for one payment.

## Release limits
Each user has a personal release limit. A checker can approve a payment only if the amount is at or
below their limit. Payments above 1,000,000 INR need a second checker from the finance team.

## Encryption
Beneficiary account numbers are stored encrypted with AES-256-GCM. Only the last four digits are shown
in the UI and in logs.

## Payment states
A payment moves through DRAFT, PENDING_APPROVAL, APPROVED, SENT and finally SETTLED or FAILED.
A payment stuck in PENDING_APPROVAL for more than 24 hours is escalated to the finance lead.
