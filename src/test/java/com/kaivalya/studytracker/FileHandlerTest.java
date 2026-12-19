package com.kaivalya.studytracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileHandlerTest
{
    private static final double DELTA = 0.0001;

    // JUnit gives every test its own temporary folder and deletes it afterwards,
    // so the tests never touch your real study data.
    @TempDir
    Path tempDir;

    private FileHandler newHandler()
    {
        return new FileHandler(
            tempDir.resolve("data.csv").toString(),
            tempDir.resolve("settings.properties").toString());
    }

    // ------------------------------------------------------------------
    // escape and parseCsvLine
    // ------------------------------------------------------------------

    @Test
    void escapeWrapsInQuotesAndDoublesInnerQuotes()
    {
        assertEquals("\"Java\"", FileHandler.escape("Java"));
        assertEquals("\"Math, \"\"algebra\"\"\"", FileHandler.escape("Math, \"algebra\""));
    }

    @Test
    void parseSplitsSimpleFields()
    {
        List<String> fields = FileHandler.parseCsvLine("2026-12-19,\"Java\",2.0,\"OOP\"");

        assertEquals(List.of("2026-12-19", "Java", "2.0", "OOP"), fields);
    }

    @Test
    void parseKeepsCommasInsideQuotes()
    {
        List<String> fields = FileHandler.parseCsvLine("2026-12-19,\"Math, algebra\",1.5,\"notes\"");

        assertEquals(4, fields.size());
        assertEquals("Math, algebra", fields.get(1));
    }

    @Test
    void parseUnderstandsEscapedQuotes()
    {
        List<String> fields = FileHandler.parseCsvLine("\"say \"\"hi\"\"\"");

        assertEquals(1, fields.size());
        assertEquals("say \"hi\"", fields.get(0));
    }

    @Test
    void parseKeepsEmptyFields()
    {
        assertEquals(List.of("a", "", "c"), FileHandler.parseCsvLine("a,,c"));
    }

    @Test
    void escapeThenParseGivesTheOriginalText()
    {
        String tricky = "a, \"b\" ,c";

        assertEquals(tricky, FileHandler.parseCsvLine(FileHandler.escape(tricky)).get(0));
    }

    // ------------------------------------------------------------------
    // saving and loading logs
    // ------------------------------------------------------------------

    @Test
    void loadLogsReturnsEmptyListWhenFileDoesNotExist()
    {
        assertTrue(newHandler().loadLogs().isEmpty());
    }

    @Test
    void savedLogsAreLoadedBackExactly()
    {
        FileHandler handler = newHandler();

        List<StudyLog> logs = List.of(
            new StudyLog(LocalDate.of(2026, 12, 19), "Math, algebra", 1.5, "He said \"hi\", then left"),
            new StudyLog(LocalDate.of(2026, 12, 18), "Java", 2.0, "OOP"));

        assertTrue(handler.saveLogs(logs));

        ArrayList<StudyLog> loaded = handler.loadLogs();

        assertEquals(2, loaded.size());

        for(int i = 0; i < logs.size(); i++)
        {
            assertEquals(logs.get(i).getDate(), loaded.get(i).getDate());
            assertEquals(logs.get(i).getSubject(), loaded.get(i).getSubject());
            assertEquals(logs.get(i).getDuration(), loaded.get(i).getDuration(), DELTA);
            assertEquals(logs.get(i).getDescription(), loaded.get(i).getDescription());
        }
    }

    @Test
    void loadLogsSkipsBadLinesAndKeepsGoodOnes() throws IOException
    {
        String content =
            "Date,Subject,Duration,Description\n" +
            "2026-12-19,\"Java\",2.0,\"good line\"\n" +
            "this line is garbage\n" +
            "2026-13-45,\"Bad date\",1.0,\"month 13 does not exist\"\n" +
            "2026-12-18,\"C\",abc,\"duration is not a number\"\n" +
            "\n" +
            "2026-12-17,\"Maths\",1.0,\"another good line\"\n";

        Files.writeString(tempDir.resolve("data.csv"), content);

        ArrayList<StudyLog> loaded = newHandler().loadLogs();

        assertEquals(2, loaded.size());
        assertEquals("Java", loaded.get(0).getSubject());
        assertEquals("Maths", loaded.get(1).getSubject());
    }

    // ------------------------------------------------------------------
    // daily goal
    // ------------------------------------------------------------------

    @Test
    void dailyGoalIsZeroWhenNothingIsSaved()
    {
        assertEquals(0, newHandler().loadDailyGoal(), DELTA);
    }

    @Test
    void savedDailyGoalIsLoadedBack()
    {
        FileHandler handler = newHandler();

        assertTrue(handler.saveDailyGoal(2.5));
        assertEquals(2.5, handler.loadDailyGoal(), DELTA);
    }

    @Test
    void invalidDailyGoalIsIgnored() throws IOException
    {
        Path settings = tempDir.resolve("settings.properties");

        Files.writeString(settings, "dailyGoal=abc\n");
        assertEquals(0, newHandler().loadDailyGoal(), DELTA);

        Files.writeString(settings, "dailyGoal=30\n");
        assertEquals(0, newHandler().loadDailyGoal(), DELTA);

        Files.writeString(settings, "dailyGoal=-2\n");
        assertEquals(0, newHandler().loadDailyGoal(), DELTA);
    }
}
