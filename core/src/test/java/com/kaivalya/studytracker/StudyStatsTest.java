package com.kaivalya.studytracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

class StudyStatsTest
{
    private static final double DELTA = 0.0001;

    // Short way to write a date in December 2026, example d(19) is 2026-12-19
    private static LocalDate d(int day)
    {
        return LocalDate.of(2026, 12, day);
    }

    private static StudyLog log(LocalDate date, String subject, double hours)
    {
        return new StudyLog(date, subject, hours, "test");
    }

    // ------------------------------------------------------------------
    // dailyTotals
    // ------------------------------------------------------------------

    @Test
    void dailyTotalsAddsLogsOfTheSameDay()
    {
        List<StudyLog> logs = List.of(
            log(d(15), "Java", 2.0),
            log(d(15), "C", 1.5),
            log(d(16), "Java", 1.0));

        TreeMap<LocalDate, Double> totals = StudyStats.dailyTotals(logs);

        assertEquals(2, totals.size());
        assertEquals(3.5, totals.get(d(15)), DELTA);
        assertEquals(1.0, totals.get(d(16)), DELTA);
    }

    @Test
    void dailyTotalsOfEmptyListIsEmpty()
    {
        assertTrue(StudyStats.dailyTotals(new ArrayList<StudyLog>()).isEmpty());
    }

    // ------------------------------------------------------------------
    // subjectTotals
    // ------------------------------------------------------------------

    @Test
    void subjectTotalsIgnoresUpperAndLowerCase()
    {
        List<StudyLog> logs = List.of(
            log(d(15), "Java", 2.0),
            log(d(16), "java", 3.0),
            log(d(17), "C", 1.0));

        TreeMap<String, Double> totals = StudyStats.subjectTotals(logs);

        assertEquals(2, totals.size());
        assertEquals(5.0, totals.get("JAVA"), DELTA);
        assertEquals(1.0, totals.get("c"), DELTA);
    }

    // ------------------------------------------------------------------
    // weeklyTotals and monthlyTotals
    // ------------------------------------------------------------------

    @Test
    void weeklyTotalsGroupsMondayToSunday()
    {
        // 2026-12-14 is a Monday, 2026-12-20 is a Sunday, 2026-12-21 is the next Monday
        Map<LocalDate, Double> daily = Map.of(
            d(14), 1.0,
            d(15), 2.0,
            d(20), 3.0,
            d(21), 4.0);

        TreeMap<LocalDate, double[]> weeks = StudyStats.weeklyTotals(daily);

        assertEquals(2, weeks.size());

        double[] firstWeek = weeks.get(d(14));
        assertEquals(6.0, firstWeek[0], DELTA);   // total hours
        assertEquals(3.0, firstWeek[1], DELTA);   // days studied

        double[] secondWeek = weeks.get(d(21));
        assertEquals(4.0, secondWeek[0], DELTA);
        assertEquals(1.0, secondWeek[1], DELTA);
    }

    @Test
    void monthlyTotalsGroupsByMonth()
    {
        Map<LocalDate, Double> daily = Map.of(
            LocalDate.of(2026, 11, 30), 2.0,
            LocalDate.of(2026, 12, 1), 1.0,
            LocalDate.of(2026, 12, 15), 3.0);

        TreeMap<YearMonth, double[]> months = StudyStats.monthlyTotals(daily);

        assertEquals(2, months.size());

        double[] november = months.get(YearMonth.of(2026, 11));
        assertEquals(2.0, november[0], DELTA);
        assertEquals(1.0, november[1], DELTA);

        double[] december = months.get(YearMonth.of(2026, 12));
        assertEquals(4.0, december[0], DELTA);
        assertEquals(2.0, december[1], DELTA);
    }

    // ------------------------------------------------------------------
    // qualifies
    // ------------------------------------------------------------------

    @Test
    void withoutGoalAnyStudyQualifies()
    {
        Map<LocalDate, Double> daily = Map.of(d(15), 0.5);

        assertTrue(StudyStats.qualifies(daily, d(15), 0));
        assertFalse(StudyStats.qualifies(daily, d(16), 0));
    }

    @Test
    void withGoalOnlyReachingTheGoalQualifies()
    {
        Map<LocalDate, Double> daily = Map.of(d(15), 1.5, d(16), 2.0);

        assertFalse(StudyStats.qualifies(daily, d(15), 2.0));
        assertTrue(StudyStats.qualifies(daily, d(16), 2.0));
    }

    @Test
    void decimalSumsDoNotBreakTheGoal()
    {
        // In Java, 0.1 + 0.7 is 0.7999999999999999, but it should still count as 0.8
        List<StudyLog> logs = List.of(
            log(d(15), "Java", 0.1),
            log(d(15), "C", 0.7));

        Map<LocalDate, Double> daily = StudyStats.dailyTotals(logs);

        assertTrue(StudyStats.qualifies(daily, d(15), 0.8));
    }

    // ------------------------------------------------------------------
    // currentStreak
    // ------------------------------------------------------------------

    @Test
    void currentStreakCountsDaysUpToToday()
    {
        Map<LocalDate, Double> daily = Map.of(d(17), 1.0, d(18), 1.0, d(19), 1.0);

        assertEquals(3, StudyStats.currentStreak(daily, 0, d(19)));
    }

    @Test
    void currentStreakIsNotBrokenWhileTodayIsStillOpen()
    {
        // Nothing studied yet today (19th), but 17th and 18th were done
        Map<LocalDate, Double> daily = Map.of(d(17), 1.0, d(18), 1.0);

        assertEquals(2, StudyStats.currentStreak(daily, 0, d(19)));
    }

    @Test
    void currentStreakStopsAtAGap()
    {
        Map<LocalDate, Double> daily = Map.of(d(17), 1.0, d(19), 1.0);

        assertEquals(1, StudyStats.currentStreak(daily, 0, d(19)));
    }

    @Test
    void currentStreakIsZeroAfterTwoMissedDays()
    {
        Map<LocalDate, Double> daily = Map.of(d(15), 1.0, d(16), 1.0);

        assertEquals(0, StudyStats.currentStreak(daily, 0, d(19)));
    }

    @Test
    void currentStreakIsZeroWithNoData()
    {
        assertEquals(0, StudyStats.currentStreak(Map.of(), 0, d(19)));
    }

    @Test
    void currentStreakWithGoalSkipsDaysBelowTheGoal()
    {
        // 18th is below the goal of 2 hours, so only today counts
        Map<LocalDate, Double> daily = Map.of(d(17), 2.0, d(18), 1.0, d(19), 2.0);

        assertEquals(1, StudyStats.currentStreak(daily, 2.0, d(19)));
    }

    // ------------------------------------------------------------------
    // longestStreak
    // ------------------------------------------------------------------

    @Test
    void longestStreakFindsTheLongestRun()
    {
        Map<LocalDate, Double> daily = Map.of(
            d(1), 1.0, d(2), 1.0, d(3), 1.0,        // 3 days
            d(10), 1.0, d(11), 1.0);                // 2 days

        assertEquals(3, StudyStats.longestStreak(daily, 0));
    }

    @Test
    void longestStreakWithGoalIgnoresDaysBelowTheGoal()
    {
        Map<LocalDate, Double> daily = Map.of(
            d(1), 2.0, d(2), 2.0, d(3), 0.5, d(4), 2.0, d(5), 2.0, d(6), 2.0);

        assertEquals(3, StudyStats.longestStreak(daily, 2.0));
    }

    @Test
    void longestStreakIsZeroWithNoData()
    {
        assertEquals(0, StudyStats.longestStreak(Map.of(), 0));
    }

    @Test
    void longestStreakOfASingleDayIsOne()
    {
        assertEquals(1, StudyStats.longestStreak(Map.of(d(15), 1.0), 0));
    }

    // ------------------------------------------------------------------
    // bestDay
    // ------------------------------------------------------------------

    @Test
    void bestDayIsTheDayWithMostHours()
    {
        Map<LocalDate, Double> daily = Map.of(d(15), 1.0, d(16), 4.5, d(17), 2.0);

        assertEquals(d(16), StudyStats.bestDay(daily));
    }

    @Test
    void bestDayPicksTheEarliestOnATie()
    {
        Map<LocalDate, Double> daily = Map.of(d(15), 3.0, d(17), 3.0);

        assertEquals(d(15), StudyStats.bestDay(daily));
    }

    @Test
    void bestDayIsNullWithNoData()
    {
        assertNull(StudyStats.bestDay(Map.of()));
    }

    // ------------------------------------------------------------------
    // bar
    // ------------------------------------------------------------------

    @Test
    void barShowsTheRightNumberOfHashes()
    {
        assertEquals("[#####-----]", StudyStats.bar(50, 10));
        assertEquals("[###-------]", StudyStats.bar(33.3, 10));
    }

    @Test
    void barHandlesZeroAndFull()
    {
        assertEquals("[----------]", StudyStats.bar(0, 10));
        assertEquals("[##########]", StudyStats.bar(100, 10));
    }

    @Test
    void barIsCappedForValuesOutsideZeroToHundred()
    {
        assertEquals("[##########]", StudyStats.bar(150, 10));
        assertEquals("[----------]", StudyStats.bar(-5, 10));
    }
}
