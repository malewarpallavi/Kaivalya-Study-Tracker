/*
-------------------------------------------------------------------------------------------------------------------
    Project Title   : Kaivalya Study Tracker
    Author          : Pallavi Malewar
    Description     : A console-based Java application to track study logs with features to insert,
                      view, edit, delete, search, summarize, and export study sessions.
                      Includes a daily goal, study streaks, weekly / monthly summaries and a
                      subject report with text bars.
                      Data is saved automatically and loaded again on the next run.
    Language        : Java
    Created On      : November 2025
    Version         : 1.3  (goal, streaks, weekly/monthly summary, subject report)
-------------------------------------------------------------------------------------------------------------------
*/

import java.util.*;
import java.io.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;

class StudyLog
{
    public LocalDate Date;
    public String Subject;
    public double Duration;
    public String Description;

    public StudyLog(LocalDate A, String B, double C, String D)
    {
        this.Date = A;
        this.Subject = B;
        this.Duration = C;
        this.Description = D;
    }

    @Override
    public String toString()
    {
        return Date + " | " + Subject + " | " + Duration + " | " + Description;
    }

    public LocalDate getDate()
    {
        return Date;
    }

    public String getSubject()
    {
        return Subject;
    }

    public double getDuration()
    {
        return Duration;
    }

    public String getDescription()
    {
        return Description;
    }

    public void setDate(LocalDate A)
    {
        this.Date = A;
    }

    public void setSubject(String B)
    {
        this.Subject = B;
    }

    public void setDuration(double C)
    {
        this.Duration = C;
    }

    public void setDescription(String D)
    {
        this.Description = D;
    }
}

// One shared Scanner and safe input methods (no crashes on wrong input)
class InputHelper
{
    private static Scanner scannerObj = new Scanner(System.in);

    // Whole number between min and max
    public static int ReadInt(String message, int min, int max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim();

            try
            {
                int value = Integer.parseInt(line);

                if(value >= min && value <= max)
                {
                    return value;
                }
            }
            catch(NumberFormatException eobj)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number between " + min + " and " + max + ".");
        }
    }

    // Decimal number greater than min and up to max
    public static double ReadDouble(String message, double min, double max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim();

            try
            {
                double value = Double.parseDouble(line);

                if(value > min && value <= max)
                {
                    return value;
                }
            }
            catch(NumberFormatException eobj)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number greater than " + min + " and up to " + max + ".");
        }
    }

    // Same as ReadDouble, but pressing Enter returns null (used to keep the old value while editing)
    public static Double ReadOptionalDouble(String message, double min, double max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim();

            if(line.isEmpty())
            {
                return null;
            }

            try
            {
                double value = Double.parseDouble(line);

                if(value > min && value <= max)
                {
                    return value;
                }
            }
            catch(NumberFormatException eobj)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number greater than " + min + " and up to " + max + ", or press Enter to skip.");
        }
    }

    // Text that cannot be empty
    public static String ReadText(String message)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim();

            if(!line.isEmpty())
            {
                return line;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    // Text that may be empty (empty means "keep old value" or "skip")
    public static String ReadOptionalText(String message)
    {
        System.out.print(message);
        return scannerObj.nextLine().trim();
    }

    // Date in YYYY-MM-DD format. If defaultValue is not null, pressing Enter returns it.
    public static LocalDate ReadDate(String message, LocalDate defaultValue)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim();

            if(line.isEmpty() && defaultValue != null)
            {
                return defaultValue;
            }

            try
            {
                LocalDate dobj = LocalDate.parse(line);

                if(dobj.isAfter(LocalDate.now()))
                {
                    System.out.println("Date cannot be in the future.");
                }
                else
                {
                    return dobj;
                }
            }
            catch(DateTimeParseException eobj)
            {
                System.out.println("Invalid date. Use the format YYYY-MM-DD (example : 2026-12-19).");
            }
        }
    }

    // Yes / No question
    public static boolean ReadYesNo(String message)
    {
        while(true)
        {
            System.out.print(message);
            String line = scannerObj.nextLine().trim().toLowerCase();

            if(line.equals("y") || line.equals("yes"))
            {
                return true;
            }

            if(line.equals("n") || line.equals("no"))
            {
                return false;
            }

            System.out.println("Please type y or n.");
        }
    }
}

class StudyTracker
{
    // Data Structure to hold the data about Study
    private ArrayList <StudyLog> Database = new ArrayList <StudyLog> ();

    // Daily goal in hours (0 means no goal is set)
    private double DailyGoal = 0;

    // File used for automatic save / load
    private static final String DATA_FILE = "KaivalyaStudyData.csv";

    // File used to remember settings such as the daily goal
    private static final String SETTINGS_FILE = "KaivalyaSettings.properties";

    // File created when the user chooses the Export option
    private static final String EXPORT_FILE = "KaivalyaStudy.csv";

    private static final String LINE =
        "---------------------------------------------------------------------------------------------------------------------------------------------";

    private void PrintLine()
    {
        System.out.println(LINE);
    }

    // Format a number with 2 decimals (avoids ugly values like 3.5999999)
    private String Fmt(double value)
    {
        return String.format("%.2f", value);
    }

    // Text bar like [#####-----] for a percentage between 0 and 100
    private String Bar(double percent, int width)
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
    // CSV helpers
    // ---------------------------------------------------------------------

    // Wrap a value in quotes and double any quotes inside it
    private String Escape(String value)
    {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Split one CSV line into fields, understanding quoted fields
    private ArrayList <String> ParseCsvLine(String line)
    {
        ArrayList <String> fields = new ArrayList <String> ();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for(int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);

            if(inQuotes)
            {
                if(c == '"')
                {
                    if(i + 1 < line.length() && line.charAt(i + 1) == '"')
                    {
                        current.append('"');    // escaped quote
                        i++;
                    }
                    else
                    {
                        inQuotes = false;
                    }
                }
                else
                {
                    current.append(c);
                }
            }
            else
            {
                if(c == '"')
                {
                    inQuotes = true;
                }
                else if(c == ',')
                {
                    fields.add(current.toString());
                    current.setLength(0);
                }
                else
                {
                    current.append(c);
                }
            }
        }

        fields.add(current.toString());
        return fields;
    }

    // Write all logs to the given file. Returns true on success.
    private boolean WriteToFile(String fileName)
    {
        try(FileWriter fwobj = new FileWriter(fileName))
        {
            fwobj.write("Date,Subject,Duration,Description\n");

            for(StudyLog sobj : Database)
            {
                fwobj.write(sobj.getDate() + "," +
                            Escape(sobj.getSubject()) + "," +
                            sobj.getDuration() + "," +
                            Escape(sobj.getDescription()) + "\n");
            }
            return true;
        }
        catch(IOException eobj)
        {
            return false;
        }
    }

    // ---------------------------------------------------------------------
    // Persistence
    // ---------------------------------------------------------------------

    public void LoadData()
    {
        File fobj = new File(DATA_FILE);

        if(!fobj.exists())
        {
            return;     // first run, nothing to load
        }

        int loaded = 0;
        int skipped = 0;

        try(BufferedReader br = new BufferedReader(new FileReader(fobj)))
        {
            String line = br.readLine();    // skip header

            while((line = br.readLine()) != null)
            {
                if(line.trim().isEmpty())
                {
                    continue;
                }

                try
                {
                    ArrayList <String> f = ParseCsvLine(line);

                    LocalDate date = LocalDate.parse(f.get(0).trim());
                    String subject = f.get(1);
                    double duration = Double.parseDouble(f.get(2).trim());
                    String description = f.get(3);

                    Database.add(new StudyLog(date, subject, duration, description));
                    loaded++;
                }
                catch(DateTimeParseException | NumberFormatException | IndexOutOfBoundsException eobj)
                {
                    skipped++;      // bad line, ignore it
                }
            }
        }
        catch(IOException eobj)
        {
            System.out.println("Could not read saved data file.");
            return;
        }

        System.out.println("Loaded " + loaded + " study log(s) from " + DATA_FILE);

        if(skipped > 0)
        {
            System.out.println("Skipped " + skipped + " invalid line(s).");
        }
    }

    public void SaveData()
    {
        if(!WriteToFile(DATA_FILE))
        {
            System.out.println("Warning: could not save data to " + DATA_FILE);
        }
    }

    public void LoadSettings()
    {
        File fobj = new File(SETTINGS_FILE);

        if(!fobj.exists())
        {
            return;
        }

        try(FileReader frobj = new FileReader(fobj))
        {
            Properties pobj = new Properties();
            pobj.load(frobj);

            DailyGoal = Double.parseDouble(pobj.getProperty("dailyGoal", "0"));

            if(DailyGoal < 0 || DailyGoal > 24)
            {
                DailyGoal = 0;
            }
        }
        catch(IOException | NumberFormatException eobj)
        {
            DailyGoal = 0;
        }
    }

    public void SaveSettings()
    {
        Properties pobj = new Properties();
        pobj.setProperty("dailyGoal", String.valueOf(DailyGoal));

        try(FileWriter fwobj = new FileWriter(SETTINGS_FILE))
        {
            pobj.store(fwobj, "Kaivalya Study Tracker settings");
        }
        catch(IOException eobj)
        {
            System.out.println("Warning: could not save settings to " + SETTINGS_FILE);
        }
    }

    // ---------------------------------------------------------------------
    // Common calculations
    // ---------------------------------------------------------------------

    // Total study hours for each date (sorted by date)
    private TreeMap <LocalDate, Double> DailyTotals()
    {
        TreeMap <LocalDate, Double> tobj = new TreeMap <LocalDate, Double> ();

        for(StudyLog sobj : Database)
        {
            tobj.merge(sobj.getDate(), sobj.getDuration(), Double::sum);
        }

        return tobj;
    }

    // A day counts for the streak if the goal is reached (or any study if no goal is set)
    private boolean Qualifies(Map <LocalDate, Double> daily, LocalDate day)
    {
        Double total = daily.get(day);

        if(total == null)
        {
            return false;
        }

        if(DailyGoal > 0)
        {
            return total >= DailyGoal;
        }

        return total > 0;
    }

    // Days in a row up to today. If today is not done yet, the streak is counted up to yesterday.
    private int CurrentStreak(Map <LocalDate, Double> daily)
    {
        LocalDate day = LocalDate.now();

        if(!Qualifies(daily, day))
        {
            day = day.minusDays(1);
        }

        int streak = 0;

        while(Qualifies(daily, day))
        {
            streak++;
            day = day.minusDays(1);
        }

        return streak;
    }

    private int LongestStreak(TreeMap <LocalDate, Double> daily)
    {
        int longest = 0;
        int run = 0;
        LocalDate prev = null;

        for(LocalDate day : daily.keySet())
        {
            if(!Qualifies(daily, day))
            {
                run = 0;
                prev = null;
                continue;
            }

            if(prev != null && day.equals(prev.plusDays(1)))
            {
                run++;
            }
            else
            {
                run = 1;
            }

            prev = day;

            if(run > longest)
            {
                longest = run;
            }
        }

        return longest;
    }

    // Print the day with the most study hours
    private void PrintBestDay(TreeMap <LocalDate, Double> daily)
    {
        LocalDate bestDay = null;
        double bestHours = 0;

        for(Map.Entry <LocalDate, Double> eobj : daily.entrySet())
        {
            if(eobj.getValue() > bestHours)
            {
                bestHours = eobj.getValue();
                bestDay = eobj.getKey();
            }
        }

        if(bestDay != null)
        {
            System.out.println("Best study day : " + bestDay + " (" + Fmt(bestHours) + " hours)");
        }
    }

    // ---------------------------------------------------------------------
    // Features
    // ---------------------------------------------------------------------

    public void InsertLog()
    {
        PrintLine();
        System.out.println("-------------------------------------------------Please Enter Valid Details of Your Study----------------------------------------------------");
        PrintLine();

        LocalDate today = LocalDate.now();

        LocalDate lobj = InputHelper.ReadDate("Enter the date (YYYY-MM-DD) or press Enter for today (" + today + ") : ", today);
        String sub = InputHelper.ReadText("Please provide the name of Subject : ");
        double dur = InputHelper.ReadDouble("Enter the time period of your study (in hours, max 24) : ", 0, 24);
        String desc = InputHelper.ReadText("Please provide the description about the study for future reference : ");

        Database.add(new StudyLog(lobj, sub, dur, desc));

        SaveData();

        System.out.println("Study Log gets stored successfully");

        // Show goal progress for today
        if(DailyGoal > 0)
        {
            double todayTotal = DailyTotals().getOrDefault(today, 0.0);
            System.out.println("Today's progress : " + Fmt(todayTotal) + " / " + Fmt(DailyGoal) + " hours");
        }

        PrintLine();
    }

    public void DisplayLog()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            PrintLine();
            return;
        }

        System.out.println("---------------------------------------------------Log Report From Kaivalya Study Tracker----------------------------------------------------");
        PrintLine();

        for(int i = 0; i < Database.size(); i++)
        {
            System.out.println((i + 1) + ". " + Database.get(i));
        }

        PrintLine();
    }

    public void EditLog()
    {
        if(Database.isEmpty())
        {
            PrintLine();
            System.out.println("Nothing to edit as database is empty");
            PrintLine();
            return;
        }

        DisplayLog();

        int no = InputHelper.ReadInt("Enter the log number to edit (0 to cancel) : ", 0, Database.size());

        if(no == 0)
        {
            System.out.println("Edit cancelled.");
            return;
        }

        StudyLog sobj = Database.get(no - 1);

        System.out.println("Editing : " + sobj);
        System.out.println("Press Enter on any field to keep the old value.");

        sobj.setDate(InputHelper.ReadDate("New date (YYYY-MM-DD) [" + sobj.getDate() + "] : ", sobj.getDate()));

        String sub = InputHelper.ReadOptionalText("New subject [" + sobj.getSubject() + "] : ");
        if(!sub.isEmpty())
        {
            sobj.setSubject(sub);
        }

        Double dur = InputHelper.ReadOptionalDouble("New duration in hours [" + sobj.getDuration() + "] : ", 0, 24);
        if(dur != null)
        {
            sobj.setDuration(dur);
        }

        String desc = InputHelper.ReadOptionalText("New description [" + sobj.getDescription() + "] : ");
        if(!desc.isEmpty())
        {
            sobj.setDescription(desc);
        }

        SaveData();

        System.out.println("Study Log updated successfully");
        System.out.println("Now : " + sobj);
    }

    public void DeleteLog()
    {
        if(Database.isEmpty())
        {
            PrintLine();
            System.out.println("Nothing to delete as database is empty");
            PrintLine();
            return;
        }

        DisplayLog();

        int no = InputHelper.ReadInt("Enter the log number to delete (0 to cancel) : ", 0, Database.size());

        if(no == 0)
        {
            System.out.println("Delete cancelled.");
            return;
        }

        StudyLog sobj = Database.get(no - 1);

        System.out.println("You selected : " + sobj);

        if(InputHelper.ReadYesNo("Are you sure you want to delete this log? (y/n) : "))
        {
            Database.remove(no - 1);
            SaveData();
            System.out.println("Study Log deleted successfully");
        }
        else
        {
            System.out.println("Delete cancelled.");
        }
    }

    public void SearchLog()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to search as database is empty");
            PrintLine();
            return;
        }

        System.out.println("1. Search by Subject");
        System.out.println("2. Search by keyword in Description");
        System.out.println("3. Search by Date range");

        int type = InputHelper.ReadInt("Enter search type : ", 1, 3);

        String keyword = "";
        LocalDate from = null;
        LocalDate to = null;

        if(type == 1)
        {
            keyword = InputHelper.ReadText("Enter subject (or part of it) : ").toLowerCase();
        }
        else if(type == 2)
        {
            keyword = InputHelper.ReadText("Enter keyword : ").toLowerCase();
        }
        else
        {
            from = InputHelper.ReadDate("Enter start date (YYYY-MM-DD) : ", null);
            to = InputHelper.ReadDate("Enter end date (YYYY-MM-DD) : ", null);

            if(from.isAfter(to))
            {
                LocalDate temp = from;
                from = to;
                to = temp;
                System.out.println("Start date was after end date, so they were swapped.");
            }
        }

        PrintLine();
        System.out.println("-------------------------------------------------------Search Results------------------------------------------------------------------------");
        PrintLine();

        int count = 0;
        double total = 0;

        for(int i = 0; i < Database.size(); i++)
        {
            StudyLog sobj = Database.get(i);
            boolean match = false;

            if(type == 1)
            {
                match = sobj.getSubject().toLowerCase().contains(keyword);
            }
            else if(type == 2)
            {
                match = sobj.getDescription().toLowerCase().contains(keyword);
            }
            else
            {
                match = !sobj.getDate().isBefore(from) && !sobj.getDate().isAfter(to);
            }

            if(match)
            {
                System.out.println((i + 1) + ". " + sobj);
                count++;
                total = total + sobj.getDuration();
            }
        }

        if(count == 0)
        {
            System.out.println("No matching study logs found.");
        }
        else
        {
            PrintLine();
            System.out.println("Matches : " + count + " | Total Study : " + Fmt(total) + " hours");
        }

        PrintLine();
    }

    public void ExportCSV()
    {
        if(Database.isEmpty())
        {
            System.out.println("Nothing to export as database is empty");
            return;
        }

        if(WriteToFile(EXPORT_FILE))
        {
            System.out.println("Log exported successfully to " + EXPORT_FILE);
        }
        else
        {
            System.out.println("Exception occured while creating csv file");
            System.out.println("Report this issue to Kaivalya Infosystems");
        }
    }

    public void SummaryByDate()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            PrintLine();
            return;
        }

        System.out.println("-----------------------------------------------Summary By Date from Kaivalya Study Tracker App-----------------------------------------------");
        PrintLine();

        TreeMap <LocalDate, Double> tobj = DailyTotals();

        for(LocalDate ldobj : tobj.keySet())
        {
            System.out.println("Date : " + ldobj + " | Total Study : " + Fmt(tobj.get(ldobj)));
        }

        PrintLine();
    }

    public void SummaryBySubject()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            PrintLine();
            return;
        }

        System.out.println("----------------------------------------------------Summary By Subject From Kaivalya Study Tracker-------------------------------------------");
        PrintLine();

        // Case-insensitive, so "Java" and "java" are counted as one subject
        TreeMap <String, Double> tobj = new TreeMap <String, Double> (String.CASE_INSENSITIVE_ORDER);

        for(StudyLog sobj : Database)
        {
            tobj.merge(sobj.getSubject(), sobj.getDuration(), Double::sum);
        }

        for(String str : tobj.keySet())
        {
            System.out.println("Subject : " + str + " | Total Study : " + Fmt(tobj.get(str)));
        }

        PrintLine();
    }

    // Weekly (Monday to Sunday) or monthly totals
    public void SummaryWeekMonth()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            PrintLine();
            return;
        }

        System.out.println("1. Weekly summary");
        System.out.println("2. Monthly summary");

        int choice = InputHelper.ReadInt("Enter your choice : ", 1, 2);

        TreeMap <LocalDate, Double> daily = DailyTotals();

        PrintLine();

        if(choice == 1)
        {
            System.out.println("---------------------------------------------------------Weekly Summary----------------------------------------------------------------------");
            PrintLine();

            // key = Monday of the week, value = {total hours, days studied}
            TreeMap <LocalDate, double[]> weeks = new TreeMap <LocalDate, double[]> ();

            for(Map.Entry <LocalDate, Double> eobj : daily.entrySet())
            {
                LocalDate monday = eobj.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

                double[] data = weeks.computeIfAbsent(monday, k -> new double[2]);
                data[0] = data[0] + eobj.getValue();
                data[1] = data[1] + 1;
            }

            for(Map.Entry <LocalDate, double[]> eobj : weeks.entrySet())
            {
                double[] data = eobj.getValue();

                System.out.println("Week " + eobj.getKey() + " to " + eobj.getKey().plusDays(6) +
                                   " | Total : " + Fmt(data[0]) + " h" +
                                   " | Days studied : " + (int) data[1] +
                                   " | Avg per studied day : " + Fmt(data[0] / data[1]) + " h");
            }
        }
        else
        {
            System.out.println("--------------------------------------------------------Monthly Summary----------------------------------------------------------------------");
            PrintLine();

            // key = year and month, value = {total hours, days studied}
            TreeMap <YearMonth, double[]> months = new TreeMap <YearMonth, double[]> ();

            for(Map.Entry <LocalDate, Double> eobj : daily.entrySet())
            {
                YearMonth ym = YearMonth.from(eobj.getKey());

                double[] data = months.computeIfAbsent(ym, k -> new double[2]);
                data[0] = data[0] + eobj.getValue();
                data[1] = data[1] + 1;
            }

            for(Map.Entry <YearMonth, double[]> eobj : months.entrySet())
            {
                double[] data = eobj.getValue();

                System.out.println("Month " + eobj.getKey() +
                                   " | Total : " + Fmt(data[0]) + " h" +
                                   " | Days studied : " + (int) data[1] +
                                   " | Avg per studied day : " + Fmt(data[0] / data[1]) + " h");
            }
        }

        PrintLine();
        PrintBestDay(daily);
        PrintLine();
    }

    // Daily goal progress, streaks, and setting the goal
    public void GoalAndStreak()
    {
        PrintLine();
        System.out.println("1. View goal progress and streak");
        System.out.println("2. Set daily goal");

        int choice = InputHelper.ReadInt("Enter your choice : ", 1, 2);

        if(choice == 2)
        {
            Double goal = InputHelper.ReadOptionalDouble("Enter daily goal in hours (max 24), or press Enter to remove the goal : ", 0, 24);

            if(goal == null)
            {
                DailyGoal = 0;
                System.out.println("Daily goal removed.");
            }
            else
            {
                DailyGoal = goal;
                System.out.println("Daily goal set to " + Fmt(DailyGoal) + " hours.");
            }

            SaveSettings();
            PrintLine();
            return;
        }

        TreeMap <LocalDate, Double> daily = DailyTotals();
        double todayTotal = daily.getOrDefault(LocalDate.now(), 0.0);

        PrintLine();
        System.out.println("------------------------------------------------------Goal and Streak------------------------------------------------------------------------");
        PrintLine();

        if(DailyGoal > 0)
        {
            double percent = todayTotal * 100.0 / DailyGoal;

            System.out.println("Daily goal     : " + Fmt(DailyGoal) + " hours");
            System.out.println("Studied today  : " + Fmt(todayTotal) + " hours");
            System.out.println("Progress       : " + Bar(percent, 30) + " " + Math.round(percent) + "%");

            if(todayTotal >= DailyGoal)
            {
                System.out.println("Goal reached for today. Well done!");
            }
            else
            {
                System.out.println("Remaining      : " + Fmt(DailyGoal - todayTotal) + " hours to reach today's goal");
            }

            System.out.println("(Streak counts the days on which you reached your goal.)");
        }
        else
        {
            System.out.println("No daily goal is set. Choose option 2 to set one.");
            System.out.println("Studied today  : " + Fmt(todayTotal) + " hours");
            System.out.println("(Streak counts every day with at least one study log.)");
        }

        System.out.println("Current streak : " + CurrentStreak(daily) + " day(s)");
        System.out.println("Longest streak : " + LongestStreak(daily) + " day(s)");

        PrintLine();
    }

    // Share of total time for every subject, with text bars
    public void SubjectReport()
    {
        PrintLine();

        if(Database.isEmpty())
        {
            System.out.println("Nothing to display as database is empty");
            PrintLine();
            return;
        }

        System.out.println("-------------------------------------------------------Subject Report------------------------------------------------------------------------");
        PrintLine();

        TreeMap <String, Double> tobj = new TreeMap <String, Double> (String.CASE_INSENSITIVE_ORDER);
        double grand = 0;

        for(StudyLog sobj : Database)
        {
            tobj.merge(sobj.getSubject(), sobj.getDuration(), Double::sum);
            grand = grand + sobj.getDuration();
        }

        // Sort subjects from most studied to least studied
        ArrayList <Map.Entry <String, Double>> list = new ArrayList <Map.Entry <String, Double>> (tobj.entrySet());
        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for(Map.Entry <String, Double> eobj : list)
        {
            double percent = eobj.getValue() * 100.0 / grand;

            System.out.printf("%-20s %s %5.1f%%  (%s h)%n",
                              eobj.getKey(),
                              Bar(percent, 30),
                              percent,
                              Fmt(eobj.getValue()));
        }

        PrintLine();
        System.out.println("Total study time : " + Fmt(grand) + " hours");
        System.out.println("Most studied     : " + list.get(0).getKey());
        System.out.println("Least studied    : " + list.get(list.size() - 1).getKey());
        PrintLine();
    }
}

class Kaivalya_Study_Tracker
{
    public static void main(String A[])
    {
        StudyTracker stobj = new StudyTracker();

        int iChoice = 0;

        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("-----------------------------------------Welcome to Kaivalya Study Tracker Application-------------------------------------------------------");
        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");

        stobj.LoadData();
        stobj.LoadSettings();

        do
        {
            System.out.println();
            System.out.println("Please Select the Appropriate Option : ");
            System.out.println(" 1. Insert new Study Log into Database");
            System.out.println(" 2. View All Study Logs");
            System.out.println(" 3. Edit a Study Log");
            System.out.println(" 4. Delete a Study Log");
            System.out.println(" 5. Search Study Logs");
            System.out.println(" 6. Summary of Study Log by Date");
            System.out.println(" 7. Summary of Study Log by Subject");
            System.out.println(" 8. Weekly / Monthly Summary");
            System.out.println(" 9. Daily Goal and Streak");
            System.out.println("10. Subject Report (share of time)");
            System.out.println("11. Export Study Log to CSV File");
            System.out.println("12. Exit the Application");

            iChoice = InputHelper.ReadInt("Enter your choice : ", 1, 12);

            switch(iChoice)
            {
                case 1: // Insert new study log into database
                    stobj.InsertLog();
                    break;

                case 2: // view all study logs
                    stobj.DisplayLog();
                    break;

                case 3: // edit a study log
                    stobj.EditLog();
                    break;

                case 4: // delete a study log
                    stobj.DeleteLog();
                    break;

                case 5: // search study logs
                    stobj.SearchLog();
                    break;

                case 6: // summary of study log by date
                    stobj.SummaryByDate();
                    break;

                case 7: // summary of study log by subject
                    stobj.SummaryBySubject();
                    break;

                case 8: // weekly / monthly summary
                    stobj.SummaryWeekMonth();
                    break;

                case 9: // daily goal and streak
                    stobj.GoalAndStreak();
                    break;

                case 10: // subject report with bars
                    stobj.SubjectReport();
                    break;

                case 11: // export study log to csv file
                    stobj.ExportCSV();
                    break;

                case 12: // exit the application
                    stobj.SaveData();
                    stobj.SaveSettings();

                    System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
                    System.out.println("-------------------------------------------Thank You for using Kaivalya Study Log Application------------------------------------------------");
                    System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
                    break;
            }
        } while(iChoice != 12);
    }
}