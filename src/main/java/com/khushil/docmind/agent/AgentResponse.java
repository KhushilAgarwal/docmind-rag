package com.khushil.docmind.agent;

import java.util.List;

public record AgentResponse(String answer, List<String> toolsUsed, long latencyMs) {
}
