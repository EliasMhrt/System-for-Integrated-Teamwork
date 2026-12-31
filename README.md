# System for Integrated Teamwork (SIT)

SIT is a Java-based team management application developed for the Final Submission (December 30). It provides both a Swing graphical interface and a console interface for organizing students, projects, tasks, milestones, deadlines, notifications, and project updates.

Repository: https://github.com/EliasMhrt/System-for-Integrated-Teamwork

## Features

- Student accounts with Team Lead, Coordinator, and Member roles
- Project creation and member assignment
- Task creation, assignment, editing, status changes, and deletion
- Progress check-ins and project milestones
- Calendar view for project deadlines
- Project updates and member notifications
- Notification preferences
- Project visibility controls
- Data saving and loading between sessions
- File-based SIT portal synchronization
- Separate GUI and console modes

## Requirements

- Java Development Kit (JDK) 8 or later
- A terminal for compiling and running the console version

## Run the Application

Open a terminal in the project directory.

Compile the source:

```powershell
javac -encoding UTF-8 -d out src/*.java
```

Start the graphical interface:

```powershell
java -cp out SITApp
```

Start the console interface:

```powershell
java -cp out Main --console
```

## Data Files

- `data.txt` contains saved students, projects, tasks, milestones, updates, and notification settings.
- `sit_portal.txt` contains portal synchronization data.

The application loads these files on startup and writes changes when data is saved. Keep the files in the directory from which the application is run.

## Portal Status

Portal synchronization currently uses the local file portal implementation. Live HTTP or database integration is pending confirmation of the real portal endpoint, schema, authentication, and synchronization rules.

## Project Structure

```text
src/
  *.java                  Java source files
data.txt                  Saved application data
sit_portal.txt            Local portal data
SIT-Submission.zip        Submission archive
README.md                 Project documentation
```

## Team

- Bezawit Andualem
- Biruktawit Habite
- Elias Mihret
- Fenet Kassa
- Ifanus Mulatu
- Yoseph Berhe

## Notes

The GUI and console modes use the same core system classes. The source under `src/` is the final application source.
