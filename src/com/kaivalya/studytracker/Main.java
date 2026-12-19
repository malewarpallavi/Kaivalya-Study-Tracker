/*
-------------------------------------------------------------------------------------------------------------------
    Project Title   : Kaivalya Study Tracker
    Author          : Pallavi Malewar
    Description     : A console-based Java application to track study logs with features to insert,
                      view, edit, delete, search, summarize, and export study sessions.
                      Includes a daily goal, study streaks, weekly / monthly summaries and a
                      subject report with text bars.
    Language        : Java
    Created On      : November 2025
    Version         : 1.4  (split into separate files, camelCase naming, FileHandler)
-------------------------------------------------------------------------------------------------------------------
*/

package com.kaivalya.studytracker;

public class Main
{
    public static void main(String[] args)
    {
        StudyTracker tracker = new StudyTracker();

        int choice = 0;

        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("-----------------------------------------Welcome to Kaivalya Study Tracker Application-------------------------------------------------------");
        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");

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

            choice = InputHelper.readInt("Enter your choice : ", 1, 12);

            switch(choice)
            {
                case 1:
                    tracker.insertLog();
                    break;

                case 2:
                    tracker.displayLog();
                    break;

                case 3:
                    tracker.editLog();
                    break;

                case 4:
                    tracker.deleteLog();
                    break;

                case 5:
                    tracker.searchLog();
                    break;

                case 6:
                    tracker.summaryByDate();
                    break;

                case 7:
                    tracker.summaryBySubject();
                    break;

                case 8:
                    tracker.summaryWeekMonth();
                    break;

                case 9:
                    tracker.goalAndStreak();
                    break;

                case 10:
                    tracker.subjectReport();
                    break;

                case 11:
                    tracker.exportCsv();
                    break;

                case 12:
                    tracker.saveData();
                    tracker.saveSettings();

                    System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
                    System.out.println("-------------------------------------------Thank You for using Kaivalya Study Log Application------------------------------------------------");
                    System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------");
                    break;
            }
        } while(choice != 12);
    }
}
