package com.kaivalya.studytracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class StudyLogTest
{
    private static final double DELTA = 0.0001;

    @Test
    void constructorStoresAllValues()
    {
        StudyLog log = new StudyLog(LocalDate.of(2026, 12, 19), "Java", 2.5, "OOP");

        assertEquals(LocalDate.of(2026, 12, 19), log.getDate());
        assertEquals("Java", log.getSubject());
        assertEquals(2.5, log.getDuration(), DELTA);
        assertEquals("OOP", log.getDescription());
    }

    @Test
    void settersChangeTheValues()
    {
        StudyLog log = new StudyLog(LocalDate.of(2026, 12, 19), "Java", 2.5, "OOP");

        log.setDate(LocalDate.of(2026, 12, 18));
        log.setSubject("C");
        log.setDuration(1.0);
        log.setDescription("Pointers");

        assertEquals(LocalDate.of(2026, 12, 18), log.getDate());
        assertEquals("C", log.getSubject());
        assertEquals(1.0, log.getDuration(), DELTA);
        assertEquals("Pointers", log.getDescription());
    }

    @Test
    void toStringShowsAllFieldsSeparatedByBars()
    {
        StudyLog log = new StudyLog(LocalDate.of(2026, 12, 19), "Java", 2.0, "OOP");

        assertEquals("2026-12-19 | Java | 2.0 | OOP", log.toString());
    }
}
