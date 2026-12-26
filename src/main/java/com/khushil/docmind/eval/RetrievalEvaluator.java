package com.khushil.docmind.eval;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.khushil.docmind.ask.Retriever;
import com.khushil.docmind.ingest.IngestionService;
import org.springframework.ai.document.Document;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/**
 * Measures retrieval quality on a labelled question set (hit rate@k and MRR).
 * It needs only the embedding model, so it is fast and deterministic enough to track every change
 * to chunk size, threshold or embedding model.
 */
@Service
public class RetrievalEvaluator {

    record GoldenQuestion(String question, String expectedSource) {
    }

    private final Retriever retriever;

    public RetrievalEvaluator(Retriever retriever) {
        this.retriever = retriever;
    }

    public EvalReport evaluate(int k) throws IOException {
        List<GoldenQuestion> golden = loadGolden();
        List<EvalReport.Result> results = new ArrayList<>();
        for (GoldenQuestion q : golden) {
            List<Document> docs = retriever.retrieve(q.question(), k, 0.0);
            int rank = 0;
            for (int i = 0; i < docs.size(); i++) {
                if (q.expectedSource().equals(docs.get(i).getMetadata().get(IngestionService.META_SOURCE))) {
                    rank = i + 1;
                    break;
                }
            }
            String top = docs.isEmpty() ? "-" : String.valueOf(docs.get(0).getMetadata().get(IngestionService.META_SOURCE));
            results.add(new EvalReport.Result(q.question(), q.expectedSource(), rank, top));
        }
        return summarise(k, results);
    }

    static EvalReport summarise(int k, List<EvalReport.Result> results) {
        int hits = 0;
        double reciprocalSum = 0;
        for (EvalReport.Result r : results) {
            if (r.rank() > 0) {
                hits++;
                reciprocalSum += 1.0 / r.rank();
            }
        }
        int n = results.size();
        double hitRate = n == 0 ? 0 : round((double) hits / n);
        double mrr = n == 0 ? 0 : round(reciprocalSum / n);
        return new EvalReport(k, n, hits, hitRate, mrr, results);
    }

    static List<GoldenQuestion> parse(String csv) {
        return csv.lines()
            .skip(1)
            .filter(line -> !line.isBlank())
            .map(line -> {
                int sep = line.lastIndexOf('|');
                return new GoldenQuestion(line.substring(0, sep).strip(), line.substring(sep + 1).strip());
            })
            .toList();
    }

    private List<GoldenQuestion> loadGolden() throws IOException {
        return parse(new ClassPathResource("eval/golden-questions.csv").getContentAsString(StandardCharsets.UTF_8));
    }

    private static double round(double v) {
        return Math.round(v * 1000) / 1000.0;
    }
}
