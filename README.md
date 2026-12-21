# Kaivalya Study Tracker

[![Build and Test](https://github.com/malewarpallavi/Kaivalya-Study-Tracker/actions/workflows/maven.yml/badge.svg)](https://github.com/malewarpallavi/Kaivalya-Study-Tracker/actions/workflows/maven.yml)

A console-based Java application to log your study sessions, track a daily goal and streak, and see where your time goes.

**Author:** Pallavi Malewar
**Language:** Java 17 or newer
**Build tool:** Maven
**Version:** 1.5


## Features

- **Add study logs** with date (defaults to today, past dates allowed), subject, hours and description
- **View, edit and delete** logs by number
- **Search** by subject, keyword in description, or date range
- **Summaries** by date, by subject, and by week or month (total, days studied, average per day, best day)
- **Daily goal and streaks** with a progress bar, current streak and longest streak
- **Subject report** showing each subject's share of your time with text bars
- **Automatic saving:** data is saved after every change and loaded on the next start
- **CSV export** that opens correctly in Excel or Google Sheets (commas and quotes are handled)
- **Safe input:** wrong input never crashes the app, it just asks again
- **Unit tests** (JUnit 5) for the calculations, CSV handling and file loading

## Project structure

```
KaivalyaStudyTracker/
├── pom.xml
├── src/
│   ├── main/java/com/kaivalya/studytracker/
│   │   ├── Main.java          # menu and program start
│   │   ├── StudyTracker.java  # menu actions: add, edit, search, print reports
│   │   ├── StudyStats.java    # calculations: totals, weeks, months, streaks, bars
│   │   ├── StudyLog.java      # one study session (data class)
│   │   ├── FileHandler.java   # reading and writing CSV and settings files
│   │   └── InputHelper.java   # safe keyboard input
│   └── test/java/com/kaivalya/studytracker/
│       ├── StudyStatsTest.java
│       ├── FileHandlerTest.java
│       └── StudyLogTest.java
├── README.md
└── .gitignore
```

## How to build, test and run

Open a terminal in the project folder (the one that contains `pom.xml`).

**Run the tests**

```
mvn test
```

**Build the runnable jar** (this also runs the tests)

```
mvn package
```

**Run the application**

```
java -jar target/kaivalya-study-tracker-1.5.0.jar
```

Always run it from the project folder, because the data files are created in the folder you run it from.

## Data files

| File | Purpose |
|---|---|
| `KaivalyaStudyData.csv` | Your saved study logs (loaded automatically) |
| `KaivalyaSettings.properties` | Your daily goal |
| `KaivalyaStudy.csv` | Created only when you choose "Export" |

These files are listed in `.gitignore`, so your personal data is not uploaded to GitHub.

## Example

```
Subject Report
Java                 [##################------------]  60.0%  (6.00 h)
Maths                [########----------------------]  26.7%  (2.67 h)
English              [####--------------------------]  13.3%  (1.33 h)
```

## Roadmap

- [x] v1.1 Persistence, CSV fix, input validation
- [x] v1.2 Edit, delete, search, custom dates
- [x] v1.3 Daily goal, streaks, weekly/monthly summary, subject report
- [x] v1.4 Separate files, FileHandler, camelCase naming
- [x] v1.5 Maven, JUnit tests, StudyStats class
- [ ] v1.6 GitHub Actions: build and test on every push
- [ ] v2.0 Spring Boot web version with REST API
