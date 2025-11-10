# Aurora Tasks (TodoListApp)

A futuristic, elegant JavaFX desktop to-do list app with full CRUD, prioritization, filtering, animations, and dark neon-blue theme. Implements an MVC structure with JSON persistence and JUnit 5 tests.

## Objective
Build a modern to-do app demonstrating software construction principles: MVC separation, persistence, defensive coding, unit tests, and polished UI/UX with animations.

## Features
- CRUD: add, view, edit, delete tasks
- Task fields: title, description, priority (High/Medium/Low), due date, completed
- Table view with color-coded priorities
- Search and priority filter
- Sidebar: All / Today / Completed / Settings
- Floating “+” button with hover/click animations
- Dark neon theme with glassmorphism; optional light theme toggle
- JSON save on exit, load on startup (stored at `%USERPROFILE%\tasks.json`)
- Graceful confirmation and info dialogs

## Tools & Technologies
- Java 17+ (or 11+) and JavaFX 17+
- JUnit 5 for tests

## How to run
This project is build-tool agnostic (no Gradle/Maven required). Ensure JavaFX SDK is installed locally.

1. Install Java (17+) and JavaFX SDK (e.g., `C:\javafx` on Windows).
2. Compile:
   - Windows (PowerShell):
     ```
     javac --module-path "C:\javafx\lib" --add-modules javafx.controls,javafx.fxml -d out ^
       src/main/java/com/aurora/todo/model/Task.java ^
       src/main/java/com/aurora/todo/model/TaskManager.java ^
       src/main/java/com/aurora/todo/controller/TaskController.java ^
       src/main/java/com/aurora/todo/Main.java
     xcopy src\main\resources out /E /I /Y
     ```
3. Run:
   ```
   java --module-path "C:\javafx\lib" --add-modules javafx.controls,javafx.fxml -cp out com.aurora.todo.Main
   ```

> If you prefer Gradle/Maven, you can add a build later; the source layout is standard.

## Testing (JUnit 5)
The test class is at `src/test/java/com/aurora/todo/TaskManagerTest.java`. If you don’t use a build tool, download JUnit 5 jars and run with:
```
javac -d out-test -cp "junit-platform-console-standalone.jar;out" src/test/java/com/aurora/todo/TaskManagerTest.java
java -jar junit-platform-console-standalone.jar -cp out;out-test --scan-class-path
```

## Project Structure
```
src/
  main/
    java/
      com/aurora/todo/
        Main.java
      com/aurora/todo/model/
        Task.java
        TaskManager.java
      com/aurora/todo/controller/
        TaskController.java
      com/aurora/todo/view/
        TodoApp.java
    resources/
      css/futuristic.css
      fxml/Main.fxml
  test/
    java/
      com/aurora/todo/
        TaskManagerTest.java
```

## Screenshots
Add screenshots here.

## About
Aurora Tasks was created as a Software Construction lab demonstrating a clean MVC JavaFX desktop app with animations, theming, and persistence.


