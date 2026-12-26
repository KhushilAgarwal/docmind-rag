package com.khushil.docmind.eval;

import java.io.IOException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eval")
public class EvalController {

    private final RetrievalEvaluator evaluator;

    public EvalController(RetrievalEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    @GetMapping("/retrieval")
    public EvalReport retrieval(@RequestParam(defaultValue = "4") int k) throws IOException {
        if (k < 1 || k > 20) {
            throw new IllegalArgumentException("k must be between 1 and 20");
        }
        return evaluator.evaluate(k);
    }
}
