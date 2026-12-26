# Information Security Policy

## Access
Production database access is read-only by default and granted per ticket for at most 8 hours. Write
access needs approval from two senior engineers and is logged.

## Secrets
Passwords, API keys and tokens are stored only in the secrets vault, never in code, tickets or chat.
A leaked secret must be rotated within 1 hour and reported to the security team.

## Customer data
Customer bank details and identity documents are classified as restricted. They are encrypted at rest,
masked in logs, and must never be copied to a laptop or a personal email.

## Laptops
Laptops must use full-disk encryption and lock after 5 minutes of inactivity. Lost devices are reported to
IT within 2 hours.
