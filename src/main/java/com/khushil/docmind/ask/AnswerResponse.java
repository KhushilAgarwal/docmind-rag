package com.khushil.docmind.ask;

import java.util.List;

/**
 * @param grounded false when no document passed the similarity threshold; the model is not called in that case
 */
public record AnswerResponse(String answer, boolean grounded, List<Citation> citations, long latencyMs) {
}
