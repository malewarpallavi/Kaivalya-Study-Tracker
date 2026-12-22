# Kaivalya Study Tracker

[![Build and Test](https://github.com/malewarpallavi/Kaivalya-Study-Tracker/actions/workflows/maven.yml/badge.svg)](https://github.com/malewarpallavi/Kaivalya-Study-Tracker/actions/workflows/maven.yml)

A Java application to log your study sessions, track a daily goal and streak, and see where your time goes. It currently runs as a console app, and a web version is planned on top of the same shared core.

- **Author:** Pallavi Malewar
- **Language:** Java 17 or newer
- **Build tool:** Maven (multi-module)
- **Version:** 1.7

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
- **39 unit tests** (JUnit 5) for the calculations, CSV handling and file loading, run automatically by GitHub Actions on every push

## Project structure

The project has a parent and two modules. The calculations live in `core`, so a web module can reuse them later.

```
Kaivalya-Study-Tracker/
├── pom.xml                     # parent: shared settings and the module list
├── core/                       # shared logic, no printing, no files, no input
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/kaivalya/studytracker/
│       │   ├── StudyLog.java       # one study session (data class)
│       │   └── StudyStats.java     # totals, weeks, months, streaks, bars
│       └── test/java/com/kaivalya/studytracker/
│           ├── StudyLogTest.java
│           └── StudyStatsTest.java
├── console/                    # the console application
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/kaivalya/studytracker/
│       │   ├── Main.java           # menu and program start
│       │   ├── StudyTracker.java   # menu actions: add, edit, search, print reports
│       │   ├── FileHandler.java    # reading and writing CSV and settings files
│       │   └── InputHelper.java    # safe keyboard input
│       └── test/java/com/kaivalya/studytracker/
│           └── FileHandlerTest.java
├── .github/workflows/maven.yml # build and test on every push
├── README.md
└── .gitignore
```

## How to build, test and run

Open a terminal in the project folder (the one that contains the parent `pom.xml`).

**Build and run all tests**

```
mvn clean verify
```

**Run the application** (the jar already contains the `core` module)

```
java -jar console/target/kaivalya-study-tracker-console-1.7.0.jar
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

## Version history

The single-module console version is saved as the tag `v1.6-console`.

- [x] v1.1 Persistence, CSV fix, input validation
- [x] v1.2 Edit, delete, search, custom dates
- [x] v1.3 Daily goal, streaks, weekly/monthly summary, subject report
- [x] v1.4 Separate files, FileHandler, camelCase naming
- [x] v1.5 Maven, JUnit tests, StudyStats class
- [x] v1.6 GitHub Actions: build and test on every push
- [x] v1.7 Split into `core` and `console` modules
- [ ] v2.0 `web` module: Spring Boot REST API with a relational database, a web page with charts, and deployment
