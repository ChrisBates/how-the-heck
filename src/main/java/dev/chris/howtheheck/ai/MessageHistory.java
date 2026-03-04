package dev.chris.howtheheck.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageHistory {
    public record Entry(String role, String content) {}

    private final List<Entry> entries = new ArrayList<>();
    private static final int MAX_ENTRIES = 20;

    public void addUser(String content) {
        entries.add(new Entry("user", content));
        trim();
    }

    public void addAssistant(String content) {
        entries.add(new Entry("assistant", content));
        trim();
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void clear() {
        entries.clear();
    }

    private void trim() {
        while (entries.size() > MAX_ENTRIES) {
            entries.removeFirst();
        }
    }
}
