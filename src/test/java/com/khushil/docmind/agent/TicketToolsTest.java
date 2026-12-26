package com.khushil.docmind.agent;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class TicketToolsTest {

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final ToolCallRecorder recorder = new ToolCallRecorder();
    private final TicketTools tools = new TicketTools(jdbc, recorder);

    @Test
    void normalisesFriendlyValuesFromTheModel() {
        assertThat(TicketTools.normalise("in progress", TicketTools.STATUSES, "status")).isEqualTo("IN_PROGRESS");
        assertThat(TicketTools.normalise(" p1 ", TicketTools.PRIORITIES, "priority")).isEqualTo("P1");
    }

    @Test
    void rejectsValuesOutsideTheAllowList() {
        assertThatThrownBy(() -> tools.listTickets("OPEN'; DROP TABLE support_ticket;--", null, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid status");
        verifyNoInteractions(jdbc);
    }

    @Test
    @SuppressWarnings("unchecked")
    void bindsFiltersAsParametersAndRecordsTheCall() {
        tools.listTickets("open", "P1", "Payments");

        verify(jdbc).query(
            eq("SELECT id, title, status, priority, service, created_at FROM support_ticket WHERE 1=1"
                + " AND status = ? AND priority = ? AND lower(service) = ? ORDER BY created_at DESC LIMIT 20"),
            any(RowMapper.class), eq("OPEN"), eq("P1"), eq("payments"));
        assertThat(recorder.drain()).containsExactly("listTickets(status=open, priority=P1, service=Payments)");
    }

    @Test
    void ignoresNullStringsSentByTheModel() {
        tools.listTickets("null", "", null);

        var invocation = mockingDetails(jdbc).getInvocations().iterator().next();
        assertThat(invocation.getArguments()[0]).isEqualTo(
            "SELECT id, title, status, priority, service, created_at FROM support_ticket WHERE 1=1"
                + " ORDER BY created_at DESC LIMIT 20");
    }
}
