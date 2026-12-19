package com.kaivalya.studytracker;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

/**
 * The logic of the application: add, edit, delete, search and summarize study logs.
 * Files are handled by FileHandler, keyboard input by InputHelper.
 */
public class StudyTracker
{
    private static final String LINE =
        "---------------------------------------------------------------------------------------------------------------------------------------------";

    private final FileHandler fileHandler = new FileHandler();

    // Data structure to hold the study logs
    private final ArrayList<StudyLog> database;

    // Daily goal in hours (0 means no goal is set)
    private double dailyGoal;

    public StudyTracker()
    {
        database = fileHandler.loadLogs();
        dailyGoal = fileHandler.loadDailyGoal();
    }

    // ---------------------------------------------------------------------
    // Small helpers
    // ---------------------------------------------------------------------

    private void printLine()
    {
        System.out.println(LINE);
    }

    /** Format a number with 2 decimals (avoids ugly values like 3.5999999). */
    private String fmt(double value)
    {
        return String.format("%.2f", value);
    }

    /** Text bar like [#####-----] for a percentage between 0 and 100. */
    private String bar(double percent, int width)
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

    // ---------------------------------------------------------------------
    // Saving
    // ---------------------------------------------------------------------

    public void saveData()
    {
        if(!fileHandler.writeLogs(database, FileHandler.DATA_FILE))
        {
            System.out.println("Warning: could not save data to " + FileHandler.DATA_FILE);
        }
    }

    public void saveSettings()
    {
        if(!fileHandler.saveDailyGoal(dailyGoal))
        {
            System.out.println("Warning: could not save settings to " + FileHandler.SETTINGS_FILE);
        }
    }

    // ---------------------------------------------------------------------
    // Common calculations
    // ---------------------------------------------------------------------

    /** Total study hours for each date (sorted by date). */
    private TreeMap<LocalDate, Double> dailyTotals()
    {
        TreeMap<LocalDate, Double> totals = new TreeMap<LocalDate, Double>();

        for(StudyLog log : database)
        {
            totals.merge(log.getDate(), log.getDuration(), Double::sum);
        }

        return totals;
    }

    /** A day counts for the streak if the goal is reached (or any study if no goal is set). */
    private boolean qualifies(Map<LocalDate, Double> daily, LocalDate day)
    {
        Double total = daily.get(day);

        if(total == null)
        {
            return false;
        }

        if(dailyGoal > 0)
        {
            return total >= dailyGoal;
        }

        return total > 0;
    }

    /** Days in a row up to today. If today is not done yet, the streak is counted up to yesterday. */
    private int currentStreak(Map<LocalDate, Double> daily)
    {
        LocalDate day = LocalDate.now();

        if(!qualifies(daily, day))
        {
            day = day.minusDays(1);
        }

        int streak = 0;

        while(qualifies(daily, day))
        {
            streak++;
            day = day.minusDays(1);
        }

        return streak;
    }

    private int longestStreak(TreeMap<LocalDate, Double> daily)
    {
        int longest = 0;
        int run = 0;
        LocalDate previous = null;

        for(LocalDate day : daily.keySet())
        {
            if(!qualifies(daily, day))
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

    /** Print the day with the most study hours. */
    private void printBestDay(TreeMap<LocalDate, Double> daily)
    {
        LocalDate bestDay = null;
        double bestHours = 0;

        for(Map.Entry<LocalDate, Double> entry : daily.entrySet())
        {
            if(entry.getValue() > bestHours)
            {
                bestHours = entry.getValue();
                bestDay = entry.getKey();
            }
        }

        if(bestDay != null)
        {
            System.out.println("Best study day : " + bestDay + " (" + fmt(bestHours) + " hours)");
        }
    }

    // ---------------------------------------------------------------------
    // Features: add, view, edit, delete, search
    // ---------------------------------------------------------------------

    public void insertLog()
    {
        printLine();
        System.out.println("-------------------------------------------------Please Enter Valid Details of Your Study----------------------------------------------------");
        printLine();

        LocalDate today = LocalDate.now();

        LocalDate date = InputHelper.readDate("Enter the date (YYYY-MM-DD) or press Enter for today (" + today + ") : ", today);
        String subject = InputHelper.readText("Please provide the name of Subject : ");
        double duration = InputHelper.readDouble("Enter the time period of your study (in hours, max 24) : ", 0, 24);
        String description = InputHelper.readText("Please provide the description about the study for future reference : ");

        database.add(new StudyLog(date, subject, duration, description));

        saveData();

        System.out.println("Study Log gets stored successfully");

        // Show goal progress for today
        if(dailyGoal > 0)
        {
            double todayTotal = dailyTotals().getOrDefault(today, 0.0);
            System.out.println("Today's progress : " + fmt(todayTotal) + " / " + fmt(dailyGoal) + " hours");
        }

        printLine();
    }

    public void displayLog()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            printLine();
            return;
        }

        System.out.println("---------------------------------------------------Log Report From Kaivalya Study Tracker----------------------------------------------------");
        printLine();

        for(int i = 0; i < database.size(); i++)
        {
            System.out.println((i + 1) + ". " + database.get(i));
        }

        printLine();
    }

    public void editLog()
    {
        if(database.isEmpty())
        {
            printLine();
            System.out.println("Nothing to edit as database is empty");
            printLine();
            return;
        }

        displayLog();

        int number = InputHelper.readInt("Enter the log number to edit (0 to cancel) : ", 0, database.size());

        if(number == 0)
        {
            System.out.println("Edit cancelled.");
            return;
        }

        StudyLog log = database.get(number - 1);

        System.out.println("Editing : " + log);
        System.out.println("Press Enter on any field to keep the old value.");

        log.setDate(InputHelper.readDate("New date (YYYY-MM-DD) [" + log.getDate() + "] : ", log.getDate()));

        String subject = InputHelper.readOptionalText("New subject [" + log.getSubject() + "] : ");
        if(!subject.isEmpty())
        {
            log.setSubject(subject);
        }

        Double duration = InputHelper.readOptionalDouble("New duration in hours [" + log.getDuration() + "] : ", 0, 24);
        if(duration != null)
        {
            log.setDuration(duration);
        }

        String description = InputHelper.readOptionalText("New description [" + log.getDescription() + "] : ");
        if(!description.isEmpty())
        {
            log.setDescription(description);
        }

        saveData();

        System.out.println("Study Log updated successfully");
        System.out.println("Now : " + log);
    }

    public void deleteLog()
    {
        if(database.isEmpty())
        {
            printLine();
            System.out.println("Nothing to delete as database is empty");
            printLine();
            return;
        }

        displayLog();

        int number = InputHelper.readInt("Enter the log number to delete (0 to cancel) : ", 0, database.size());

        if(number == 0)
        {
            System.out.println("Delete cancelled.");
            return;
        }

        StudyLog log = database.get(number - 1);

        System.out.println("You selected : " + log);

        if(InputHelper.readYesNo("Are you sure you want to delete this log? (y/n) : "))
        {
            database.remove(number - 1);
            saveData();
            System.out.println("Study Log deleted successfully");
        }
        else
        {
            System.out.println("Delete cancelled.");
        }
    }

    public void searchLog()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to search as database is empty");
            printLine();
            return;
        }

        System.out.println("1. Search by Subject");
        System.out.println("2. Search by keyword in Description");
        System.out.println("3. Search by Date range");

        int type = InputHelper.readInt("Enter search type : ", 1, 3);

        String keyword = "";
        LocalDate from = null;
        LocalDate to = null;

        if(type == 1)
        {
            keyword = InputHelper.readText("Enter subject (or part of it) : ").toLowerCase();
        }
        else if(type == 2)
        {
            keyword = InputHelper.readText("Enter keyword : ").toLowerCase();
        }
        else
        {
            from = InputHelper.readDate("Enter start date (YYYY-MM-DD) : ", null);
            to = InputHelper.readDate("Enter end date (YYYY-MM-DD) : ", null);

            if(from.isAfter(to))
            {
                LocalDate temp = from;
                from = to;
                to = temp;
                System.out.println("Start date was after end date, so they were swapped.");
            }
        }

        printLine();
        System.out.println("-------------------------------------------------------Search Results------------------------------------------------------------------------");
        printLine();

        int count = 0;
        double total = 0;

        for(int i = 0; i < database.size(); i++)
        {
            StudyLog log = database.get(i);
            boolean match;

            if(type == 1)
            {
                match = log.getSubject().toLowerCase().contains(keyword);
            }
            else if(type == 2)
            {
                match = log.getDescription().toLowerCase().contains(keyword);
            }
            else
            {
                match = !log.getDate().isBefore(from) && !log.getDate().isAfter(to);
            }

            if(match)
            {
                System.out.println((i + 1) + ". " + log);
                count++;
                total = total + log.getDuration();
            }
        }

        if(count == 0)
        {
            System.out.println("No matching study logs found.");
        }
        else
        {
            printLine();
            System.out.println("Matches : " + count + " | Total Study : " + fmt(total) + " hours");
        }

        printLine();
    }

    public void exportCsv()
    {
        if(database.isEmpty())
        {
            System.out.println("Nothing to export as database is empty");
            return;
        }

        if(fileHandler.writeLogs(database, FileHandler.EXPORT_FILE))
        {
            System.out.println("Log exported successfully to " + FileHandler.EXPORT_FILE);
        }
        else
        {
            System.out.println("Exception occured while creating csv file");
            System.out.println("Report this issue to Kaivalya Infosystems");
        }
    }

    // ---------------------------------------------------------------------
    // Summaries and reports
    // ---------------------------------------------------------------------

    public void summaryByDate()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            printLine();
            return;
        }

        System.out.println("-----------------------------------------------Summary By Date from Kaivalya Study Tracker App-----------------------------------------------");
        printLine();

        TreeMap<LocalDate, Double> totals = dailyTotals();

        for(LocalDate date : totals.keySet())
        {
            System.out.println("Date : " + date + " | Total Study : " + fmt(totals.get(date)));
        }

        printLine();
    }

    public void summaryBySubject()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            printLine();
            return;
        }

        System.out.println("----------------------------------------------------Summary By Subject From Kaivalya Study Tracker-------------------------------------------");
        printLine();

        // Case-insensitive, so "Java" and "java" are counted as one subject
        TreeMap<String, Double> totals = new TreeMap<String, Double>(String.CASE_INSENSITIVE_ORDER);

        for(StudyLog log : database)
        {
            totals.merge(log.getSubject(), log.getDuration(), Double::sum);
        }

        for(String subject : totals.keySet())
        {
            System.out.println("Subject : " + subject + " | Total Study : " + fmt(totals.get(subject)));
        }

        printLine();
    }

    /** Weekly (Monday to Sunday) or monthly totals. */
    public void summaryWeekMonth()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            printLine();
            return;
        }

        System.out.println("1. Weekly summary");
        System.out.println("2. Monthly summary");

        int choice = InputHelper.readInt("Enter your choice : ", 1, 2);

        TreeMap<LocalDate, Double> daily = dailyTotals();

        printLine();

        if(choice == 1)
        {
            System.out.println("---------------------------------------------------------Weekly Summary----------------------------------------------------------------------");
            printLine();

            // key = Monday of the week, value = {total hours, days studied}
            TreeMap<LocalDate, double[]> weeks = new TreeMap<LocalDate, double[]>();

            for(Map.Entry<LocalDate, Double> entry : daily.entrySet())
            {
                LocalDate monday = entry.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

                double[] data = weeks.computeIfAbsent(monday, k -> new double[2]);
                data[0] = data[0] + entry.getValue();
                data[1] = data[1] + 1;
            }

            for(Map.Entry<LocalDate, double[]> entry : weeks.entrySet())
            {
                double[] data = entry.getValue();

                System.out.println("Week " + entry.getKey() + " to " + entry.getKey().plusDays(6) +
                                   " | Total : " + fmt(data[0]) + " h" +
                                   " | Days studied : " + (int) data[1] +
                                   " | Avg per studied day : " + fmt(data[0] / data[1]) + " h");
            }
        }
        else
        {
            System.out.println("--------------------------------------------------------Monthly Summary----------------------------------------------------------------------");
            printLine();

            // key = year and month, value = {total hours, days studied}
            TreeMap<YearMonth, double[]> months = new TreeMap<YearMonth, double[]>();

            for(Map.Entry<LocalDate, Double> entry : daily.entrySet())
            {
                YearMonth month = YearMonth.from(entry.getKey());

                double[] data = months.computeIfAbsent(month, k -> new double[2]);
                data[0] = data[0] + entry.getValue();
                data[1] = data[1] + 1;
            }

            for(Map.Entry<YearMonth, double[]> entry : months.entrySet())
            {
                double[] data = entry.getValue();

                System.out.println("Month " + entry.getKey() +
                                   " | Total : " + fmt(data[0]) + " h" +
                                   " | Days studied : " + (int) data[1] +
                                   " | Avg per studied day : " + fmt(data[0] / data[1]) + " h");
            }
        }

        printLine();
        printBestDay(daily);
        printLine();
    }

    /** Daily goal progress, streaks, and setting the goal. */
    public void goalAndStreak()
    {
        printLine();
        System.out.println("1. View goal progress and streak");
        System.out.println("2. Set daily goal");

        int choice = InputHelper.readInt("Enter your choice : ", 1, 2);

        if(choice == 2)
        {
            Double goal = InputHelper.readOptionalDouble("Enter daily goal in hours (max 24), or press Enter to remove the goal : ", 0, 24);

            if(goal == null)
            {
                dailyGoal = 0;
                System.out.println("Daily goal removed.");
            }
            else
            {
                dailyGoal = goal;
                System.out.println("Daily goal set to " + fmt(dailyGoal) + " hours.");
            }

            saveSettings();
            printLine();
            return;
        }

        TreeMap<LocalDate, Double> daily = dailyTotals();
        double todayTotal = daily.getOrDefault(LocalDate.now(), 0.0);

        printLine();
        System.out.println("------------------------------------------------------Goal and Streak------------------------------------------------------------------------");
        printLine();

        if(dailyGoal > 0)
        {
            double percent = todayTotal * 100.0 / dailyGoal;

            System.out.println("Daily goal     : " + fmt(dailyGoal) + " hours");
            System.out.println("Studied today  : " + fmt(todayTotal) + " hours");
            System.out.println("Progress       : " + bar(percent, 30) + " " + Math.round(percent) + "%");

            if(todayTotal >= dailyGoal)
            {
                System.out.println("Goal reached for today. Well done!");
            }
            else
            {
                System.out.println("Remaining      : " + fmt(dailyGoal - todayTotal) + " hours to reach today's goal");
            }

            System.out.println("(Streak counts the days on which you reached your goal.)");
        }
        else
        {
            System.out.println("No daily goal is set. Choose option 2 to set one.");
            System.out.println("Studied today  : " + fmt(todayTotal) + " hours");
            System.out.println("(Streak counts every day with at least one study log.)");
        }

        System.out.println("Current streak : " + currentStreak(daily) + " day(s)");
        System.out.println("Longest streak : " + longestStreak(daily) + " day(s)");

        printLine();
    }

    /** Share of total time for every subject, with text bars. */
    public void subjectReport()
    {
        printLine();

        if(database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            printLine();
            return;
        }

        System.out.println("-------------------------------------------------------Subject Report------------------------------------------------------------------------");
        printLine();

        TreeMap<String, Double> totals = new TreeMap<String, Double>(String.CASE_INSENSITIVE_ORDER);
        double grand = 0;

        for(StudyLog log : database)
        {
            totals.merge(log.getSubject(), log.getDuration(), Double::sum);
            grand = grand + log.getDuration();
        }

        // Sort subjects from most studied to least studied
        ArrayList<Map.Entry<String, Double>> list = new ArrayList<Map.Entry<String, Double>>(totals.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for(Map.Entry<String, Double> entry : list)
        {
            double percent = entry.getValue() * 100.0 / grand;

            System.out.printf("%-20s %s %5.1f%%  (%s h)%n",
                              entry.getKey(),
                              bar(percent, 30),
                              percent,
                              fmt(entry.getValue()));
        }

        printLine();
        System.out.println("Total study time : " + fmt(grand) + " hours");
        System.out.println("Most studied     : " + list.get(0).getKey());
        System.out.println("Least studied    : " + list.get(list.size() - 1).getKey());
        printLine();
    }
}
