package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void listLimitReturnsLastNEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");

        List<String> lastTwo = journal.listLimit(2);

        assertEquals(List.of("[2026-01-02T03:04:05Z] Вторая",
                "[2026-01-02T03:04:05Z] Третья"), lastTwo);
    }

    @Test void listLimitGreaterThanSizeReturnsAll() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        journal.add("Первая");
        journal.add("Вторая");
        journal.add("Третья");

        List<String> all = journal.listLimit(5);

        assertEquals(3, all.size());
        assertEquals("[2026-01-02T03:04:05Z] Первая", all.get(0));
        assertEquals("[2026-01-02T03:04:05Z] Третья", all.get(2));
    }

    @Test void listLimitOnAbsentJournalIsEmpty() throws Exception {
        assertTrue(new Journal(directory.resolve("missing.txt"), clock).listLimit(5).isEmpty());
    }

    @Test void listLimitRejectsNonPositive() {
        Journal journal = new Journal(directory.resolve("journal.txt"), clock);

        assertThrows(IllegalArgumentException.class, () -> journal.listLimit(0));
        assertThrows(IllegalArgumentException.class, () -> journal.listLimit(-1));
    }
}