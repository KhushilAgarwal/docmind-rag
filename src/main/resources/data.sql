INSERT INTO support_ticket (id, title, status, priority, service, created_at) VALUES
 (1, 'Payment batch stuck in PENDING_APPROVAL',        'OPEN',        'P1', 'payments',      now() - interval '2 hours'),
 (2, 'Duplicate webhook delivered for claim update',    'IN_PROGRESS', 'P2', 'claims',        now() - interval '1 day'),
 (3, 'Reconciliation report missing settled lines',     'OPEN',        'P2', 'reconciliation',now() - interval '3 days'),
 (4, 'Slow risk report on large portfolios',            'RESOLVED',    'P3', 'reporting',     now() - interval '10 days'),
 (5, 'LLM document check timed out',                    'OPEN',        'P2', 'ai-gateway',    now() - interval '5 hours'),
 (6, 'Statement file rejected: unknown bank format',    'RESOLVED',    'P2', 'reconciliation',now() - interval '6 days'),
 (7, 'On-call alert flapping for gateway heartbeat',    'IN_PROGRESS', 'P3', 'monitoring',    now() - interval '2 days'),
 (8, 'Maker cannot release payment above limit',        'OPEN',        'P3', 'payments',      now() - interval '1 hour')
ON CONFLICT (id) DO NOTHING;
SELECT setval('support_ticket_id_seq', (SELECT MAX(id) FROM support_ticket));
