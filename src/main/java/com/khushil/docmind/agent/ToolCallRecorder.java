package com.khushil.docmind.agent;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

/** Records which tools the model called during one agent request, so the API can show its reasoning path. */
@Component
public class ToolCallRecorder {

    private final ThreadLocal<List<String>> calls = ThreadLocal.withInitial(ArrayList::new);

    public void record(String toolCall) {
        calls.get().add(toolCall);
    }

    public List<String> drain() {
        List<String> recorded = List.copyOf(calls.get());
        calls.remove();
        return recorded;
    }
}
