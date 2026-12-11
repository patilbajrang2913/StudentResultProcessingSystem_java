package com.resultsystem;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String REPORT_DIR = "report_cards";
    private static final String RECORDS_FILE = DATA_DIR + File.separator + "students_records.csv";

    public FileManager() {
        new File(DATA_DIR).mkdirs();
        new File(REPORT_DIR).mkdirs();
    }

    public void saveAllStudents(List<Student> students) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECORDS_FILE))) {
            writer.write("RollNo,Name,Department,Subject1,Subject2,Subject3,Subject4,Subject5");
            writer.newLine();
            for (Student s : students) {
                writer.write(s.toCSV());
                writer.newLine();
            }
        }
    }

    public List<Student> loadAllStudents() throws IOException {
        List<Student> list = new ArrayList<>();
        File file = new File(RECORDS_FILE);
        if (!file.exists()) {
            return list;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        Student s = Student.fromCSV(line);
                        if (s != null) list.add(s);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return list;
    }

    public File exportSingleReportCard(Student s, int totalClassmates) throws IOException {
        String safeRoll = s.getRollNo().replaceAll("[^a-zA-Z0-9_-]", "_");
        String fileName = REPORT_DIR + File.separator + "ReportCard_" + safeRoll + "_" + s.getName().replaceAll("\\s+", "_") + ".txt";
        File outFile = new File(fileName);

        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(outFile)))) {
            writeFormattedReportCard(out, s, totalClassmates);
        }
        return outFile;
    }

    public int exportAllReportCards(List<Student> students) throws IOException {
        int count = 0;
        for (Student s : students) {
            exportSingleReportCard(s, students.size());
            count++;
        }
        return count;
    }

    public static String generateReportCardText(Student s, int totalClassmates) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        writeFormattedReportCard(pw, s, totalClassmates);
        pw.flush();
        return sw.toString();
    }

    private static void writeFormattedReportCard(PrintWriter out, Student s, int totalClassmates) {
        String dateStr = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss").format(new Date());
        out.println("==========================================================================");
        out.println("                     OFFICIAL ACADEMIC REPORT CARD                        ");
        out.println("==========================================================================");
        out.printf(" Generated On : %-27s  Academic Year: 2026-27%n", dateStr);
        out.println("--------------------------------------------------------------------------");
        out.printf(" Student Name : %-32s Roll No : %s%n", s.getName(), s.getRollNo());
        out.printf(" Department   : %-32s Class Rank: #%d of %d%n", s.getDepartment(), s.getRank(), totalClassmates);
        out.println("==========================================================================");
        out.printf(" %-4s | %-44s | %-8s | %-8s%n", "Code", "Subject Name", "Max", "Obtained");
        out.println("--------------------------------------------------------------------------");

        double[] marks = s.getMarks();
        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            String remark = marks[i] < 40 ? " (FAIL)" : "";
            out.printf(" SUB%d | %-44s | %-8d | %6.2f%s%n",
                    (i + 1), Student.SUBJECTS[i], 100, marks[i], remark);
        }

        out.println("==========================================================================");
        out.printf(" Total Marks   : %.2f / 500.00%n", s.getTotalMarks());
        out.printf(" Percentage    : %.2f%%%n", s.getPercentage());
        out.printf(" CGPA (10-pt)  : %.2f%n", s.getCgpa());
        out.printf(" Final Grade   : %s%n", s.getGrade());
        out.printf(" Result Status : %s%n", s.getStatus());
        out.println("==========================================================================");
        out.println(" Note: Minimum 40.00 marks required in each subject to qualify.");
        out.println("==========================================================================");
    }
}
