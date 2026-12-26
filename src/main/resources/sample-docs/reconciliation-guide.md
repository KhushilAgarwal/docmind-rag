# Bank Statement Reconciliation Guide

## What reconciliation does
Every morning the bank statement file is imported. Each statement line is matched to a sent payment
using the payment reference and the amount. A matched line marks the payment SETTLED; a returned line
marks it FAILED.

## Duplicate protection
Each statement file and each statement line has a unique key. If the same file is uploaded twice, the
second upload is ignored, so no transaction is ever applied twice.

## Unmatched lines
Lines that do not match any payment go to the exceptions queue. An analyst must review exceptions
within one business day.

## Supported formats
The importer supports CSV and MT940 statement files. Any other format is rejected with an
"unknown bank format" error.
