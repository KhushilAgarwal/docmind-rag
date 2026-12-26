package com.khushil.docmind.agent;

import java.time.OffsetDateTime;

public record SupportTicket(long id, String title, String status, String priority, String service, OffsetDateTime createdAt) {
}
