# EduResult Pro — Eclipse Java Project (Swing GUI + File Handling)

A professional, ready-to-import **Eclipse Java Project** (`StudentResultProcessingSystem_Eclipse`) built with Java Swing and File I/O (`BufferedReader`, `BufferedWriter`, `PrintWriter`).

## How to Import & Run in Eclipse IDE
1. Extract `StudentResultProcessingSystem_Eclipse.zip` to a folder on your computer.
2. Open **Eclipse IDE**.
3. Go to **File → Import...**
4. Expand **General** → select **Existing Projects into Workspace** → click **Next**.
5. Click **Browse...** next to *Select root directory* and select the extracted `StudentResultProcessingSystem_Eclipse` folder.
6. Ensure `StudentResultProcessingSystem_Eclipse` is checked under *Projects*, then click **Finish**.
7. In **Package Explorer**, expand `src` → `com.resultsystem`, right-click **`Main.java`**, and select **Run As → Java Application**.

## Key Features
- **Modern Dashboard UI:** Gradient header banner, 4 live KPI summary cards (Total Students, Class Average, Top Ranker, Pass Rate), hover-animated buttons, and color-coded `PASS`/`FAIL` status cells.
- **Live Result Preview:** Calculates Total Marks (out of 500), Percentage, 10-point CGPA, and Grade in real time as marks are entered.
- **Automated Class Ranking:** Automatically ranks classmates (`#1, #2, #3...`) and updates `data/students_records.csv`.
- **Report Card File Export:** Exports individual or batch `.txt` report cards to the `report_cards/` directory.
