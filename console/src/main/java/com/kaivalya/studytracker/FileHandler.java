package com.kaivalya.studytracker;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * All reading and writing of files lives here, so StudyTracker only holds the logic.
 * Later (web version) this class can be replaced by a database class.
 */
public class FileHandler
{
    // Default file for automatic save / load
    public static final String DEFAULT_DATA_FILE = "KaivalyaStudyData.csv";

    // Default file that remembers settings such as the daily goal
    public static final String DEFAULT_SETTINGS_FILE = "KaivalyaSettings.properties";

    // Created when the user chooses the Export option
    public static final String EXPORT_FILE = "KaivalyaStudy.csv";

    private final String dataFile;
    private final String settingsFile;

    /** Uses the default file names (the normal way the app runs). */
    public FileHandler()
    {
        this(DEFAULT_DATA_FILE, DEFAULT_SETTINGS_FILE);
    }

    /** Uses custom file names (handy for tests, which use temporary files). */
    public FileHandler(String dataFile, String settingsFile)
    {
        this.dataFile = dataFile;
        this.settingsFile = settingsFile;
    }

    public String getDataFile()
    {
        return dataFile;
    }

    public String getSettingsFile()
    {
        return settingsFile;
    }

    // ---------------------------------------------------------------------
    // CSV helpers
    // ---------------------------------------------------------------------

    /** Wrap a value in quotes and double any quotes inside it. */
    static String escape(String value)
    {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Split one CSV line into fields, understanding quoted fields. */
    static ArrayList<String> parseCsvLine(String line)
    {
        ArrayList<String> fields = new ArrayList<String>();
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

    // ---------------------------------------------------------------------
    // Study logs
    // ---------------------------------------------------------------------

    /** Write all logs to the given file. Returns true on success. */
    public boolean writeLogs(List<StudyLog> logs, String fileName)
    {
        try(FileWriter writer = new FileWriter(fileName))
        {
            writer.write("Date,Subject,Duration,Description\n");

            for(StudyLog log : logs)
            {
                writer.write(log.getDate() + "," +
                             escape(log.getSubject()) + "," +
                             log.getDuration() + "," +
                             escape(log.getDescription()) + "\n");
            }

            return true;
        }
        catch(IOException e)
        {
            return false;
        }
    }

    /** Save all logs to the data file. Returns true on success. */
    public boolean saveLogs(List<StudyLog> logs)
    {
        return writeLogs(logs, dataFile);
    }

    /** Read all saved logs. Returns an empty list on the first run. */
    public ArrayList<StudyLog> loadLogs()
    {
        ArrayList<StudyLog> logs = new ArrayList<StudyLog>();
        File file = new File(dataFile);

        if(!file.exists())
        {
            return logs;    // first run, nothing to load
        }

        int loaded = 0;
        int skipped = 0;

        try(BufferedReader reader = new BufferedReader(new FileReader(file)))
        {
            String line = reader.readLine();    // skip header

            while((line = reader.readLine()) != null)
            {
                if(line.trim().isEmpty())
                {
                    continue;
                }

                try
                {
                    ArrayList<String> fields = parseCsvLine(line);

                    LocalDate date = LocalDate.parse(fields.get(0).trim());
                    String subject = fields.get(1);
                    double duration = Double.parseDouble(fields.get(2).trim());
                    String description = fields.get(3);

                    logs.add(new StudyLog(date, subject, duration, description));
                    loaded++;
                }
                catch(DateTimeParseException | NumberFormatException | IndexOutOfBoundsException e)
                {
                    skipped++;      // bad line, ignore it
                }
            }
        }
        catch(IOException e)
        {
            System.out.println("Could not read saved data file.");
            return logs;
        }

        System.out.println("Loaded " + loaded + " study log(s) from " + dataFile);

        if(skipped > 0)
        {
            System.out.println("Skipped " + skipped + " invalid line(s).");
        }

        return logs;
    }

    // ---------------------------------------------------------------------
    // Settings
    // ---------------------------------------------------------------------

    /** Read the saved daily goal in hours. Returns 0 if none is saved or the value is invalid. */
    public double loadDailyGoal()
    {
        File file = new File(settingsFile);

        if(!file.exists())
        {
            return 0;
        }

        try(FileReader reader = new FileReader(file))
        {
            Properties properties = new Properties();
            properties.load(reader);

            double goal = Double.parseDouble(properties.getProperty("dailyGoal", "0"));

            if(goal < 0 || goal > 24)
            {
                return 0;
            }

            return goal;
        }
        catch(IOException | NumberFormatException e)
        {
            return 0;
        }
    }

    /** Save the daily goal in hours. Returns true on success. */
    public boolean saveDailyGoal(double goal)
    {
        Properties properties = new Properties();
        properties.setProperty("dailyGoal", String.valueOf(goal));

        try(FileWriter writer = new FileWriter(settingsFile))
        {
            properties.store(writer, "Kaivalya Study Tracker settings");
            return true;
        }
        catch(IOException e)
        {
            return false;
        }
    }
}
