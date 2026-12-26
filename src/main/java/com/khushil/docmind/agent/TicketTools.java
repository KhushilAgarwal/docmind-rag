package com.khushil.docmind.agent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Read-only access to the support_ticket table for the agent. The model never writes SQL:
 * it can only pass filter values, which are validated against allow-lists and bound as parameters.
 */
@Component
public class TicketTools {

    static final Set<String> STATUSES = Set.of("OPEN", "IN_PROGRESS", "RESOLVED");
    static final Set<String> PRIORITIES = Set.of("P1", "P2", "P3");
    static final int MAX_ROWS = 20;

    private final JdbcTemplate jdbc;
    private final ToolCallRecorder recorder;

    public TicketTools(JdbcTemplate jdbc, ToolCallRecorder recorder) {
        this.jdbc = jdbc;
        this.recorder = recorder;
    }

    @Tool(description = "List support tickets, optionally filtered by status (OPEN, IN_PROGRESS, RESOLVED), "
        + "priority (P1, P2, P3) and service name. Returns at most 20 tickets, newest first.")
    public List<SupportTicket> listTickets(
            @ToolParam(description = "OPEN, IN_PROGRESS or RESOLVED", required = false) String status,
            @ToolParam(description = "P1, P2 or P3", required = false) String priority,
            @ToolParam(description = "Service name, for example payments or claims", required = false) String service) {
        recorder.record("listTickets(status=" + status + ", priority=" + priority + ", service=" + service + ")");

        StringBuilder sql = new StringBuilder(
            "SELECT id, title, status, priority, service, created_at FROM support_ticket WHERE 1=1");
        List<Object> args = new ArrayList<>();
        if (hasText(status)) {
            sql.append(" AND status = ?");
            args.add(normalise(status, STATUSES, "status"));
        }
        if (hasText(priority)) {
            sql.append(" AND priority = ?");
            args.add(normalise(priority, PRIORITIES, "priority"));
        }
        if (hasText(service)) {
            sql.append(" AND lower(service) = ?");
            args.add(service.strip().toLowerCase(Locale.ROOT));
        }
        sql.append(" ORDER BY created_at DESC LIMIT ").append(MAX_ROWS);

        return jdbc.query(sql.toString(),
            (rs, i) -> new SupportTicket(rs.getLong("id"), rs.getString("title"), rs.getString("status"),
                rs.getString("priority"), rs.getString("service"),
                rs.getObject("created_at", java.time.OffsetDateTime.class)),
            args.toArray());
    }

    @Tool(description = "Count support tickets grouped by status and priority. Use this for 'how many' questions.")
    public Map<String, Integer> ticketCounts() {
        recorder.record("ticketCounts()");
        Map<String, Integer> counts = new LinkedHashMap<>();
        jdbc.query("SELECT status, priority, COUNT(*) AS n FROM support_ticket GROUP BY status, priority ORDER BY status, priority",
            rs -> {
                counts.put(rs.getString("status") + "/" + rs.getString("priority"), rs.getInt("n"));
            });
        return counts;
    }

    static String normalise(String value, Set<String> allowed, String field) {
        String upper = value.strip().toUpperCase(Locale.ROOT).replace(' ', '_');
        if (!allowed.contains(upper)) {
            throw new IllegalArgumentException("Invalid " + field + " '" + value + "'. Allowed: " + allowed);
        }
        return upper;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank() && !"null".equalsIgnoreCase(s.strip());
    }
}
