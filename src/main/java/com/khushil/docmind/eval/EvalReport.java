package com.khushil.docmind.eval;

import java.util.List;

public record EvalReport(int k, int questions, int hits, double hitRateAtK, double meanReciprocalRank, List<Result> results) {

    /** @param rank 1-based rank of the first chunk from the expected file, or 0 if it was not in the top k */
    public record Result(String question, String expectedSource, int rank, String topSource) {
    }
}
