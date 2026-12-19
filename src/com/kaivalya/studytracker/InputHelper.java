package com.kaivalya.studytracker;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * One shared Scanner and safe input methods.
 * Wrong input never crashes the program: the user is simply asked again.
 */
public class InputHelper
{
    private static final Scanner scanner = new Scanner(System.in);

    /** Whole number between min and max (both included). */
    public static int readInt(String message, int min, int max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            try
            {
                int value = Integer.parseInt(line);

                if(value >= min && value <= max)
                {
                    return value;
                }
            }
            catch(NumberFormatException e)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number between " + min + " and " + max + ".");
        }
    }

    /** Decimal number greater than min and up to max. */
    public static double readDouble(String message, double min, double max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            try
            {
                double value = Double.parseDouble(line);

                if(value > min && value <= max)
                {
                    return value;
                }
            }
            catch(NumberFormatException e)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number greater than " + min + " and up to " + max + ".");
        }
    }

    /** Same as readDouble, but pressing Enter returns null (keep old value / skip). */
    public static Double readOptionalDouble(String message, double min, double max)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim();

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
            catch(NumberFormatException e)
            {
                // fall through to the error message
            }

            System.out.println("Invalid input. Please enter a number greater than " + min + " and up to " + max + ", or press Enter to skip.");
        }
    }

    /** Text that cannot be empty. */
    public static String readText(String message)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            if(!line.isEmpty())
            {
                return line;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    /** Text that may be empty (empty means "keep old value" or "skip"). */
    public static String readOptionalText(String message)
    {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    /** Date in YYYY-MM-DD format. If defaultValue is not null, pressing Enter returns it. */
    public static LocalDate readDate(String message, LocalDate defaultValue)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim();

            if(line.isEmpty() && defaultValue != null)
            {
                return defaultValue;
            }

            try
            {
                LocalDate date = LocalDate.parse(line);

                if(date.isAfter(LocalDate.now()))
                {
                    System.out.println("Date cannot be in the future.");
                }
                else
                {
                    return date;
                }
            }
            catch(DateTimeParseException e)
            {
                System.out.println("Invalid date. Use the format YYYY-MM-DD (example : 2026-12-19).");
            }
        }
    }

    /** Yes / No question. */
    public static boolean readYesNo(String message)
    {
        while(true)
        {
            System.out.print(message);
            String line = scanner.nextLine().trim().toLowerCase();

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
