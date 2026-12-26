# On-call Runbook

## Severity levels
P1 means customers cannot pay or receive money; respond within 15 minutes and page the secondary.
P2 means a feature is degraded; respond within 1 hour. P3 is a minor issue handled in business hours.

## Webhook failures
Incoming claim webhooks are verified with an HMAC-SHA256 signature. Failed deliveries are retried with
exponential backoff up to 5 times. Events that still fail go to quarantine and can be replayed from the
admin screen after the root cause is fixed.

## Gateway heartbeat alerts
If the heartbeat alert fires, first check whether the device stopped sending or only the network
delayed messages. Late messages arrive within 4 minutes; a real outage shows no messages for 10
minutes or more.

## Escalation
If a P1 is not mitigated within 1 hour, escalate to the engineering manager.
