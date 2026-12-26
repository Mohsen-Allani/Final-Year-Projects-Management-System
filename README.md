# Final Year Projects Management System

A desktop application that follows the final year projects of an institute: who works on what, who supervises, who sits on the jury, and when and how the defense went.

![Demo of the application](docs/demo.gif)

[Watch the demo in full quality](docs/demo.mp4)

## What it does

- Keeps the students, the teachers and the projects, with add, edit, delete and search on every page
- Assigns a supervisor and one or two students to each project
- Creates the juries, with three different teachers as president, reviewer and examiner
- Plans the defenses and records the grades, which are accepted only from the day of the defense
- Shows how many students have a project and how many have defended it, by program

| | |
|---|---|
| ![Welcome screen](docs/screenshots/welcome.png) | ![Home page](docs/screenshots/home.png) |
| ![Students page](docs/screenshots/students.png) | ![Teachers page](docs/screenshots/teachers.png) |
| ![Projects page](docs/screenshots/projects.png) | ![Juries page](docs/screenshots/juries.png) |
| ![Defenses page](docs/screenshots/defenses.png) | |

## How it works

The screens are made with JavaFX and the data is stored in MySQL. Each page has its own layout file and controller, and each table of the database has one class that reads and writes it.

| Table | Content |
|---|---|
| `student`, `teacher` | ID of 8 digits, name, email, and program or position |
| `project` | title, supervisor, one or two students |
| `jury` | president, reviewer, examiner and an optional guest |
| `defense` | date, time, room and grade |

A student or a teacher who is used in a project or a jury cannot be deleted. Deleting a project also deletes its jury and its defense. A project is validated when its grade is above 10 out of 20.

## Run it

You need JDK 17 or later, with the environment variable `JAVA_HOME` set to its folder, and a MySQL or MariaDB server, for example the one in XAMPP.

1. Start MySQL, then import `database/schema.sql` and `database/sample_data.sql` in that order, with phpMyAdmin or from the Windows Command Prompt or a Linux terminal:

   ```
   mysql -u root < database/schema.sql
   mysql -u root < database/sample_data.sql
   ```

   The sample people and projects are invented.

2. Start the application. The first start downloads Maven and the libraries.

   On Windows:

   ```
   .\mvnw.cmd javafx:run
   ```

   On Linux or macOS:

   ```
   sh mvnw javafx:run
   ```

The application connects to `localhost:3306` as `root` without a password, the default of XAMPP. To use another server, set the environment variables `DB_URL`, `DB_USER` and `DB_PASSWORD`.

## Structure

```
database/                                     script of the database and sample data
src/main/java/com/example/projectmanager/
    App.java                                  starts the application
    controller/                               one controller per page
    database/                                 one class per table
    model/                                    student, teacher, project, jury, defense
src/main/resources/com/example/projectmanager/
    *.fxml, *.css, images/                    layouts, styles and pictures
```

## Authors

[Mohsen Allani](https://github.com/Mohsen-Allani) and [Mahmoud BenAbdelkader](https://github.com/Mahmoud-ABK), April 2024. This repository continues their [shared project](https://github.com/Mahmoud-ABK/Final-year-project-management-tool-Java-project-).
