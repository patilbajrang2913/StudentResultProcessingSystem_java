package com.resultsystem;

import java.io.Serializable;

public class Student implements Comparable<Student>, Serializable {
    private static final long serialVersionUID = 1L;

    private String rollNo;
    private String name;
    private String department;
    private double[] marks; // 5 subjects
    private double totalMarks;
    private double percentage;
    private double cgpa;
    private String grade;
    private String status;
    private int rank;

    public static final String[] SUBJECTS = {
        "Object-Oriented Analysis & Design (OOAD)",
        "Java Programming",
        "Operating Systems (OS)",
        "Data Structures & Algorithms (DSA)",
        "AI & Machine Learning (AIML)"
    };

    public Student(String rollNo, String name, String department, double[] marks) {
        this.rollNo = rollNo.trim();
        this.name = name.trim();
        this.department = department.trim();
        this.marks = marks;
        calculateResults();
    }

    public void calculateResults() {
        double sum = 0;
        boolean failedAny = false;
        for (double m : marks) {
            sum += m;
            if (m < 40.0) {
                failedAny = true;
            }
        }
        this.totalMarks = sum;
        this.percentage = (sum / (marks.length * 100.0)) * 100.0;
        this.cgpa = Math.round((this.percentage / 9.5) * 100.0) / 100.0;
        if (this.cgpa > 10.0) this.cgpa = 10.0;

        if (failedAny) {
            this.grade = "F";
            this.status = "FAIL";
        } else if (percentage >= 90) {
            this.grade = "O (Outstanding)";
            this.status = "PASS";
        } else if (percentage >= 80) {
            this.grade = "A+ (Excellent)";
            this.status = "PASS";
        } else if (percentage >= 70) {
            this.grade = "A (Very Good)";
            this.status = "PASS";
        } else if (percentage >= 60) {
            this.grade = "B+ (Good)";
            this.status = "PASS";
        } else if (percentage >= 50) {
            this.grade = "B (Above Average)";
            this.status = "PASS";
        } else if (percentage >= 40) {
            this.grade = "C (Pass)";
            this.status = "PASS";
        } else {
            this.grade = "F";
            this.status = "FAIL";
        }
    }

    @Override
    public int compareTo(Student other) {
        return Double.compare(other.totalMarks, this.totalMarks);
    }

    public String toCSV() {
        StringBuilder sb = new StringBuilder();
        sb.append(escapeCSV(rollNo)).append(",")
          .append(escapeCSV(name)).append(",")
          .append(escapeCSV(department));
        for (double m : marks) {
            sb.append(",").append(m);
        }
        return sb.toString();
    }

    public static Student fromCSV(String line) {
        String[] parts = line.split(",");
        if (parts.length < 8) return null;
        String roll = parts[0].trim();
        String name = parts[1].trim();
        String dept = parts[2].trim();
        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            marks[i] = Double.parseDouble(parts[3 + i].trim());
        }
        return new Student(roll, name, dept, marks);
    }

    private String escapeCSV(String val) {
        return val.replace(",", " ");
    }

    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double[] getMarks() { return marks; }
    public double getTotalMarks() { return totalMarks; }
    public double getPercentage() { return percentage; }
    public double getCgpa() { return cgpa; }
    public String getGrade() { return grade; }
    public String getStatus() { return status; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
}
