package com.kaivalya.studytracker;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * All the calculations of the application (totals, weekly / monthly grouping, streaks).
 * These methods only take data and return results. They never print or read input,
 * so they are easy to test with JUnit.
 */
public class StudyStats
{
    // Tiny allowance so that decimal sums like 0.1 + 0.7 still count as 0.8
    private static final double EPSILON = 1e-9;

    private StudyStats()
    {
        // utility class, no objects needed
    }

    /** Total study hours for each date (sorted by date). */
    public static TreeMap<LocalDate, Double> dailyTotals(List<StudyLog> logs)
    {
        TreeMap<LocalDate, Double> totals = new TreeMap<LocalDate, Double>();

        for(StudyLog log : logs)
        {
            totals.merge(log.getDate(), log.getDuration(), Double::sum);
        }

        return totals;
    }

    /** Total study hours for each subject. "Java" and "java" count as one subject. */
    public static TreeMap<String, Double> subjectTotals(List<StudyLog> logs)
    {
        TreeMap<String, Double> totals = new TreeMap<String, Double>(String.CASE_INSENSITIVE_ORDER);

        for(StudyLog log : logs)
        {
            totals.merge(log.getSubject(), log.getDuration(), Double::sum);
        }

        return totals;
    }

    /**
     * Groups daily totals into weeks (Monday to Sunday).
     * Key = Monday of the week, value = {total hours, days studied}.
     */
    public static TreeMap<LocalDate, double[]> weeklyTotals(Map<LocalDate, Double> daily)
    {
        TreeMap<LocalDate, double[]> weeks = new TreeMap<LocalDate, double[]>();

        for(Map.Entry<LocalDate, Double> entry : daily.entrySet())
        {
            LocalDate monday = entry.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            double[] data = weeks.computeIfAbsent(monday, k -> new double[2]);
            data[0] = data[0] + entry.getValue();
            data[1] = data[1] + 1;
        }

        return weeks;
    }

    /**
     * Groups daily totals into months.
     * Key = year and month, value = {total hours, days studied}.
     */
    public static TreeMap<YearMonth, double[]> monthlyTotals(Map<LocalDate, Double> daily)
    {
        TreeMap<YearMonth, double[]> months = new TreeMap<YearMonth, double[]>();

        for(Map.Entry<LocalDate, Double> entry : daily.entrySet())
        {
            YearMonth month = YearMonth.from(entry.getKey());

            double[] data = months.computeIfAbsent(month, k -> new double[2]);
            data[0] = data[0] + entry.getValue();
            data[1] = data[1] + 1;
        }

        return months;
    }

    /**
     * A day counts for the streak if the goal is reached.
     * If no goal is set (goal is 0), any study on that day counts.
     */
    public static boolean qualifies(Map<LocalDate, Double> daily, LocalDate day, double goal)
    {
        Double total = daily.get(day);

        if(total == null)
        {
            return false;
        }

        if(goal > 0)
        {
            return total + EPSILON >= goal;
        }

        return total > 0;
    }

    /**
     * Days in a row up to today.
     * If today does not qualify yet, the streak is counted up to yesterday,
     * so the streak is not broken until the day is over.
     */
    public static int currentStreak(Map<LocalDate, Double> daily, double goal, LocalDate today)
    {
        LocalDate day = today;

        if(!qualifies(daily, day, goal))
        {
            day = day.minusDays(1);
        }

        int streak = 0;

        while(qualifies(daily, day, goal))
        {
            streak++;
            day = day.minusDays(1);
        }

        return streak;
    }

    /** The longest run of qualifying days in a row, anywhere in the history. */
    public static int longestStreak(Map<LocalDate, Double> daily, double goal)
    {
        TreeMap<LocalDate, Double> sorted = new TreeMap<LocalDate, Double>(daily);

        int longest = 0;
        int run = 0;
        LocalDate previous = null;

        for(LocalDate day : sorted.keySet())
        {
            if(!qualifies(sorted, day, goal))
            {
                run = 0;
                previous = null;
                continue;
            }

            if(previous != null && day.equals(previous.plusDays(1)))
            {
                run++;
            }
            else
            {
                run = 1;
            }

            previous = day;

            if(run > longest)
            {
                longest = run;
            }
        }

        return longest;
    }

    /** The date with the most study hours (the earliest one if there is a tie), or null if empty. */
    public static LocalDate bestDay(Map<LocalDate, Double> daily)
    {
        LocalDate best = null;
        double bestHours = 0;

        for(Map.Entry<LocalDate, Double> entry : new TreeMap<LocalDate, Double>(daily).entrySet())
        {
            if(entry.getValue() > bestHours)
            {
                bestHours = entry.getValue();
                best = entry.getKey();
            }
        }

        return best;
    }

    /** Text bar like [#####-----] for a percentage between 0 and 100 (values outside are capped). */
    public static String bar(double percent, int width)
    {
        int filled = (int) Math.round(percent * width / 100.0);

        if(filled > width)
        {
            filled = width;
        }

        if(filled < 0)
        {
            filled = 0;
        }

        StringBuilder sb = new StringBuilder("[");

        for(int i = 0; i < width; i++)
        {
            sb.append(i < filled ? '#' : '-');
        }

        sb.append("]");
        return sb.toString();
    }
}
