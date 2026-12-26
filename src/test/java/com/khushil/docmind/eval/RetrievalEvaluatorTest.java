package com.khushil.docmind.eval;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RetrievalEvaluatorTest {

    @Test
    void computesHitRateAndMeanReciprocalRank() {
        List<EvalReport.Result> results = List.of(
            new EvalReport.Result("q1", "a.md", 1, "a.md"),
            new EvalReport.Result("q2", "b.md", 2, "c.md"),
            new EvalReport.Result("q3", "c.md", 0, "a.md"),
            new EvalReport.Result("q4", "d.md", 4, "a.md"));

        EvalReport report = RetrievalEvaluator.summarise(4, results);

        assertThat(report.hits()).isEqualTo(3);
        assertThat(report.hitRateAtK()).isEqualTo(0.75);
        // (1 + 1/2 + 0 + 1/4) / 4 = 0.4375
        assertThat(report.meanReciprocalRank()).isEqualTo(0.438);
    }

    @Test
    void parsesGoldenFileWithPipeSeparator() {
        String csv = "question|expectedSource\nHow many days? Is it 24|leave-policy.md\n\n";

        assertThat(RetrievalEvaluator.parse(csv))
            .singleElement()
            .satisfies(q -> {
                assertThat(q.question()).isEqualTo("How many days? Is it 24");
                assertThat(q.expectedSource()).isEqualTo("leave-policy.md");
            });
    }
}
