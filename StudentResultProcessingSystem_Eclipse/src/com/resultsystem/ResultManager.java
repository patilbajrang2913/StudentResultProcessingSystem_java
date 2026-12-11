package com.resultsystem;

import java.io.IOException;
import java.util.*;

public class ResultManager {
    private List<Student> students;
    private FileManager fileManager;

    public ResultManager() {
        this.fileManager = new FileManager();
        this.students = new ArrayList<>();
        loadFromFile();
    }

    public void loadFromFile() {
        try {
            this.students = fileManager.loadAllStudents();
            recalculateRanks();
        } catch (IOException e) {
            System.err.println("Error loading records: " + e.getMessage());
        }
    }

    public void addOrUpdateStudent(Student newStudent) throws IOException {
        students.removeIf(s -> s.getRollNo().equalsIgnoreCase(newStudent.getRollNo()));
        students.add(newStudent);
        recalculateRanks();
        fileManager.saveAllStudents(students);
    }

    public boolean deleteStudent(String rollNo) throws IOException {
        boolean removed = students.removeIf(s -> s.getRollNo().equalsIgnoreCase(rollNo));
        if (removed) {
            recalculateRanks();
            fileManager.saveAllStudents(students);
        }
        return removed;
    }

    public void recalculateRanks() {
        Collections.sort(students);
        for (int i = 0; i < students.size(); i++) {
            if (i > 0 && Double.compare(students.get(i).getTotalMarks(), students.get(i - 1).getTotalMarks()) == 0) {
                students.get(i).setRank(students.get(i - 1).getRank());
            } else {
                students.get(i).setRank(i + 1);
            }
        }
    }

    public List<Student> getStudents() {
        return students;
    }

    public Student findByRollNo(String rollNo) {
        for (Student s : students) {
            if (s.getRollNo().equalsIgnoreCase(rollNo.trim())) {
                return s;
            }
        }
        return null;
    }

    public FileManager getFileManager() {
        return fileManager;
    }
}
