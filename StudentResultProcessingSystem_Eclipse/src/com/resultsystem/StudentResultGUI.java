package com.resultsystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class StudentResultGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private ResultManager resultManager;

    // Input fields
    private JTextField txtRollNo;
    private JTextField txtName;
    private JComboBox<String> cmbDept;
    private JTextField[] txtMarks;

    // Live calculation preview labels
    private JLabel lblLiveTotal;
    private JLabel lblLivePercent;
    private JLabel lblLiveCgpa;
    private JLabel lblLiveGrade;

    // Top KPI Summary Cards
    private JLabel kpiTotalStudents;
    private JLabel kpiClassAvg;
    private JLabel kpiTopScorer;
    private JLabel kpiPassRate;

    // Table and Report Preview
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextArea txtReportPreview;
    private JTextField txtSearch;

    // Modern UI Color Palette (Indigo / Slate / Emerald Theme)
    private final Color HEADER_START = new Color(15, 23, 42);      // Deep Slate Dark
    private final Color HEADER_END   = new Color(30, 58, 138);     // Royal Indigo
    private final Color PRIMARY_BTN  = new Color(37, 99, 235);     // Vibrant Blue
    private final Color SUCCESS_BTN  = new Color(5, 150, 105);     // Emerald Green
    private final Color SAMPLE_BTN   = new Color(109, 40, 217);    // Deep Violet
    private final Color DANGER_BTN   = new Color(220, 38, 38);     // Crimson Red
    private final Color NEUTRAL_BTN  = new Color(71, 85, 105);     // Slate Gray
    private final Color BG_COLOR     = new Color(241, 245, 249);   // Soft Cool Gray
    private final Color CARD_BG      = Color.WHITE;
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public StudentResultGUI() {
        resultManager = new ResultManager();
        initUI();
        refreshDashboard("");
    }

    private void initUI() {
        setTitle("EduResult Pro — Student Result Processing & Report Card System (Eclipse Edition)");
        setSize(1300, 810);
        setMinimumSize(new Dimension(1120, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(0, 12));

        // 1. Gradient Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, HEADER_START, getWidth(), 0, HEADER_END);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel titleLabel = new JLabel("EDURESULT PRO — STUDENT RESULT PROCESSING SYSTEM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Real-Time CGPA Calculator  |  Automated Class Ranking  |  Persistent CSV & Report Card File Engine");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);

        JLabel badgeLabel = new JLabel("  JAVA SWING + FILE I/O  ");
        badgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badgeLabel.setForeground(new Color(167, 243, 208));
        badgeLabel.setBorder(new LineBorder(new Color(52, 211, 153), 1, true));

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(badgeLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Body (KPI Strip at Top + Left Entry Form + Right Table/Preview)
        JPanel bodyWrapper = new JPanel(new BorderLayout(14, 14));
        bodyWrapper.setBackground(BG_COLOR);
        bodyWrapper.setBorder(new EmptyBorder(0, 16, 16, 16));

        bodyWrapper.add(createKpiStrip(), BorderLayout.NORTH);
        bodyWrapper.add(createFormPanel(), BorderLayout.WEST);
        bodyWrapper.add(createRightPanel(), BorderLayout.CENTER);

        add(bodyWrapper, BorderLayout.CENTER);
    }

    private JPanel createKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 4, 14, 0));
        strip.setBackground(BG_COLOR);

        kpiTotalStudents = new JLabel("0");
        kpiClassAvg      = new JLabel("0.00%");
        kpiTopScorer     = new JLabel("N/A");
        kpiPassRate      = new JLabel("0.0%");

        strip.add(buildKpiCard("TOTAL STUDENTS", kpiTotalStudents, new Color(37, 99, 235)));
        strip.add(buildKpiCard("CLASS AVERAGE", kpiClassAvg, new Color(13, 148, 136)));
        strip.add(buildKpiCard("TOP RANKER (#1)", kpiTopScorer, new Color(124, 58, 237)));
        strip.add(buildKpiCard("PASS PERCENTAGE", kpiPassRate, new Color(5, 150, 105)));

        return strip;
    }

    private JPanel buildKpiCard(String title, JLabel valueLabel, Color accentBar) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 4, 0, 0, accentBar),
                BorderFactory.createCompoundBorder(
                        new MatteBorder(1, 0, 1, 1, BORDER_COLOR),
                        new EmptyBorder(10, 14, 10, 14)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        valueLabel.setForeground(new Color(15, 23, 42));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormPanel() {
        JPanel formCard = new JPanel(new BorderLayout(10, 10));
        formCard.setPreferredSize(new Dimension(420, 0));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel formHeader = new JLabel("Student Marks Entry Form");
        formHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formHeader.setForeground(HEADER_END);
        formHeader.setBorder(new EmptyBorder(0, 0, 6, 0));
        formCard.add(formHeader, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.36;
        fieldsPanel.add(createLabel("Roll Number *:"), gbc);
        txtRollNo = createTextField();
        gbc.gridx = 1; gbc.weightx = 0.64;
        fieldsPanel.add(txtRollNo, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.36;
        fieldsPanel.add(createLabel("Student Name *:"), gbc);
        txtName = createTextField();
        gbc.gridx = 1; gbc.weightx = 0.64;
        fieldsPanel.add(txtName, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.36;
        fieldsPanel.add(createLabel("Department:"), gbc);
        String[] depts = {"Computer Technology", "Computer Engineering", "Information Technology", "AI & Data Science", "Electronics & Telecom"};
        cmbDept = new JComboBox<>(depts);
        cmbDept.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbDept.setBackground(Color.WHITE);
        gbc.gridx = 1; gbc.weightx = 0.64;
        fieldsPanel.add(cmbDept, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JLabel marksHeader = new JLabel("Subject-Wise Marks (0 – 100)");
        marksHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        marksHeader.setForeground(PRIMARY_BTN);
        marksHeader.setBorder(new EmptyBorder(8, 0, 2, 0));
        fieldsPanel.add(marksHeader, gbc);
        gbc.gridwidth = 1;
        row++;

        txtMarks = new JTextField[Student.SUBJECTS.length];
        String[] shortNames = {"1. OOAD:", "2. Java Prog.:", "3. Operating Sys.:", "4. DSA:", "5. AI & ML:"};

        KeyAdapter liveCalcListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateLivePreview();
            }
        };

        for (int i = 0; i < Student.SUBJECTS.length; i++) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.44;
            JLabel subLbl = createLabel(shortNames[i]);
            subLbl.setToolTipText(Student.SUBJECTS[i]);
            fieldsPanel.add(subLbl, gbc);

            txtMarks[i] = createTextField();
            txtMarks[i].addKeyListener(liveCalcListener);
            gbc.gridx = 1; gbc.weightx = 0.56;
            fieldsPanel.add(txtMarks[i], gbc);
            row++;
        }

        // Live Calculation Summary Card
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JPanel liveBox = new JPanel(new GridLayout(2, 2, 8, 6));
        liveBox.setBackground(new Color(239, 246, 255));
        liveBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(191, 219, 254), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        lblLiveTotal   = new JLabel("Total: 0 / 500");
        lblLivePercent = new JLabel("Percent: 0.00%");
        lblLiveCgpa    = new JLabel("CGPA: 0.00");
        lblLiveGrade   = new JLabel("Grade: -");

        Font statFont = new Font("Segoe UI", Font.BOLD, 13);
        lblLiveTotal.setFont(statFont);
        lblLivePercent.setFont(statFont);
        lblLiveCgpa.setFont(statFont);
        lblLiveGrade.setFont(statFont);
        lblLiveCgpa.setForeground(HEADER_END);
        lblLiveGrade.setForeground(SUCCESS_BTN);

        liveBox.add(lblLiveTotal);
        liveBox.add(lblLivePercent);
        liveBox.add(lblLiveCgpa);
        liveBox.add(lblLiveGrade);

        JPanel wrapperBox = new JPanel(new BorderLayout());
        wrapperBox.setBackground(CARD_BG);
        wrapperBox.setBorder(new EmptyBorder(8, 0, 4, 0));
        wrapperBox.add(liveBox, BorderLayout.CENTER);
        fieldsPanel.add(wrapperBox, gbc);

        formCard.add(fieldsPanel, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setBackground(CARD_BG);

        JButton btnSave         = createButton("Calculate & Save", PRIMARY_BTN);
        JButton btnClear        = createButton("Clear Fields", NEUTRAL_BTN);
        JButton btnExportSingle = createButton("Save Report (.txt)", SUCCESS_BTN);
        JButton btnLoadSample   = createButton("Load Sample Data", SAMPLE_BTN);

        btnSave.addActionListener(e -> handleSaveStudent());
        btnClear.addActionListener(e -> clearForm());
        btnExportSingle.addActionListener(e -> handleExportSelectedReport());
        btnLoadSample.addActionListener(e -> handleLoadSampleData());

        btnPanel.add(btnSave);
        btnPanel.add(btnClear);
        btnPanel.add(btnExportSingle);
        btnPanel.add(btnLoadSample);

        formCard.add(btnPanel, BorderLayout.SOUTH);
        return formCard;
    }

    private JPanel createRightPanel() {
        JPanel rightContainer = new JPanel(new GridLayout(2, 1, 12, 12));
        rightContainer.setBackground(BG_COLOR);

        // Top Half: Class Ranking & Results Table
        JPanel tableCard = new JPanel(new BorderLayout(8, 8));
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(CARD_BG);
        JLabel tblTitle = new JLabel("Class Merit Leaderboard & Rankings (Auto-Persisted to CSV)");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tblTitle.setForeground(HEADER_END);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBox.setBackground(CARD_BG);
        JLabel lblSearch = new JLabel("Filter:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchBox.add(lblSearch);

        txtSearch = new JTextField(15);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setToolTipText("Search by Roll No or Student Name");
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshTableOnly(txtSearch.getText());
            }
        });
        searchBox.add(txtSearch);

        topBar.add(tblTitle, BorderLayout.WEST);
        topBar.add(searchBox, BorderLayout.EAST);
        tableCard.add(topBar, BorderLayout.NORTH);

        String[] columns = {"Rank", "Roll No", "Student Name", "Department", "Total (500)", "Percentage", "CGPA", "Grade", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        studentTable.setShowVerticalLines(false);
        studentTable.setGridColor(BORDER_COLOR);
        studentTable.setSelectionBackground(new Color(219, 234, 254));
        studentTable.setSelectionForeground(new Color(15, 23, 42));
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        studentTable.getTableHeader().setBackground(new Color(248, 250, 252));
        studentTable.getTableHeader().setForeground(new Color(51, 65, 85));
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom cell renderer for striped rows & colored PASS/FAIL status
        DefaultTableCellRenderer customRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(column == 2 || column == 3 ? JLabel.LEFT : JLabel.CENTER);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(new Color(30, 41, 59));
                }

                if (column == 0) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    if (!isSelected) setForeground(HEADER_END);
                } else if (column == 8 && value != null) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    if ("PASS".equals(value.toString())) {
                        setForeground(new Color(5, 150, 105));
                    } else {
                        setForeground(new Color(220, 38, 38));
                    }
                }
                return c;
            }
        };

        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
        }

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                int selectedRow = studentTable.getSelectedRow();
                String rollNo = tableModel.getValueAt(selectedRow, 1).toString();
                Student s = resultManager.findByRollNo(rollNo);
                if (s != null) {
                    populateForm(s);
                    String reportText = FileManager.generateReportCardText(s, resultManager.getStudents().size());
                    txtReportPreview.setText(reportText);
                    txtReportPreview.setCaretPosition(0);
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Table Bottom Actions
        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tableActions.setBackground(CARD_BG);

        JButton btnExportAll = createButton("Export All Report Cards (.txt)", SUCCESS_BTN);
        JButton btnDelete    = createButton("Delete Selected", DANGER_BTN);

        btnExportAll.addActionListener(e -> handleExportAllReports());
        btnDelete.addActionListener(e -> handleDeleteStudent());

        tableActions.add(btnExportAll);
        tableActions.add(btnDelete);
        tableCard.add(tableActions, BorderLayout.SOUTH);

        // Bottom Half: Dark-Styled Terminal/Console Report Card Preview
        JPanel previewCard = new JPanel(new BorderLayout(8, 8));
        previewCard.setBackground(CARD_BG);
        previewCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel previewTitle = new JLabel("Generated Report Card File Preview (Select a student row to inspect)");
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        previewTitle.setForeground(HEADER_END);
        previewCard.add(previewTitle, BorderLayout.NORTH);

        txtReportPreview = new JTextArea();
        txtReportPreview.setEditable(false);
        txtReportPreview.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtReportPreview.setBackground(new Color(15, 23, 42));
        txtReportPreview.setForeground(new Color(226, 232, 240));
        txtReportPreview.setCaretColor(Color.WHITE);
        txtReportPreview.setBorder(new EmptyBorder(10, 12, 10, 12));
        txtReportPreview.setText("Enter student marks on the left and click 'Calculate & Save' (or 'Load Sample Data') to generate ranked report cards.");

        JScrollPane previewScroll = new JScrollPane(txtReportPreview);
        previewScroll.setBorder(new LineBorder(new Color(30, 41, 59), 1));
        previewCard.add(previewScroll, BorderLayout.CENTER);

        rightContainer.add(tableCard);
        rightContainer.add(previewCard);
        return rightContainer;
    }

    private void updateKpiStats() {
        List<Student> list = resultManager.getStudents();
        int total = list.size();
        kpiTotalStudents.setText(String.valueOf(total));

        if (total == 0) {
            kpiClassAvg.setText("0.00%");
            kpiTopScorer.setText("N/A");
            kpiPassRate.setText("0.0%");
            return;
        }

        double sumPct = 0;
        int passCount = 0;
        for (Student s : list) {
            sumPct += s.getPercentage();
            if ("PASS".equals(s.getStatus())) passCount++;
        }

        Student topper = list.get(0); // Sorted by rank
        kpiClassAvg.setText(String.format("%.2f%%", sumPct / total));
        kpiTopScorer.setText(topper.getName() + " (" + String.format("%.1f%%", topper.getPercentage()) + ")");
        kpiPassRate.setText(String.format("%.1f%% (%d/%d)", (passCount * 100.0) / total, passCount, total));
    }

    private void updateLivePreview() {
        try {
            double sum = 0;
            boolean fail = false;
            for (JTextField tf : txtMarks) {
                String text = tf.getText().trim();
                double val = text.isEmpty() ? 0 : Double.parseDouble(text);
                if (val < 0 || val > 100) {
                    lblLiveGrade.setText("Grade: Invalid (0-100)");
                    return;
                }
                if (!text.isEmpty() && val < 40) fail = true;
                sum += val;
            }
            double pct = (sum / 500.0) * 100.0;
            double cgpa = Math.min(10.0, Math.round((pct / 9.5) * 100.0) / 100.0);

            lblLiveTotal.setText(String.format("Total: %.1f / 500", sum));
            lblLivePercent.setText(String.format("Percent: %.2f%%", pct));
            lblLiveCgpa.setText(String.format("CGPA: %.2f", cgpa));

            if (fail) lblLiveGrade.setText("Grade: F (Fail)");
            else if (pct >= 90) lblLiveGrade.setText("Grade: O");
            else if (pct >= 80) lblLiveGrade.setText("Grade: A+");
            else if (pct >= 70) lblLiveGrade.setText("Grade: A");
            else if (pct >= 60) lblLiveGrade.setText("Grade: B+");
            else if (pct >= 50) lblLiveGrade.setText("Grade: B");
            else if (pct >= 40) lblLiveGrade.setText("Grade: C");
            else lblLiveGrade.setText("Grade: F");
        } catch (NumberFormatException ex) {
            lblLiveGrade.setText("Grade: Enter Numbers");
        }
    }

    private void handleSaveStudent() {
        String roll = txtRollNo.getText().trim();
        String name = txtName.getText().trim();
        String dept = (String) cmbDept.getSelectedItem();

        if (roll.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Roll Number and Student Name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double[] marks = new double[Student.SUBJECTS.length];
        try {
            for (int i = 0; i < Student.SUBJECTS.length; i++) {
                String mStr = txtMarks[i].getText().trim();
                if (mStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter marks for " + Student.SUBJECTS[i], "Missing Marks", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double val = Double.parseDouble(mStr);
                if (val < 0 || val > 100) {
                    JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100 for " + Student.SUBJECTS[i], "Invalid Range", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                marks[i] = val;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for marks.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Student student = new Student(roll, name, dept, marks);
            resultManager.addOrUpdateStudent(student);
            refreshDashboard(txtSearch.getText());

            Student saved = resultManager.findByRollNo(roll);
            if (saved != null) {
                txtReportPreview.setText(FileManager.generateReportCardText(saved, resultManager.getStudents().size()));
                txtReportPreview.setCaretPosition(0);
            }
            JOptionPane.showMessageDialog(this, "Student record saved and class ranks updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save data to file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportSelectedReport() {
        String roll = txtRollNo.getText().trim();
        Student s = resultManager.findByRollNo(roll);
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Please save or select a student record first.", "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            File file = resultManager.getFileManager().exportSingleReportCard(s, resultManager.getStudents().size());
            JOptionPane.showMessageDialog(this,
                    "Report card saved successfully to:\n" + file.getAbsolutePath(),
                    "Report Card Exported", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing report card file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportAllReports() {
        List<Student> list = resultManager.getStudents();
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student records available to export.", "Empty List", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int count = resultManager.getFileManager().exportAllReportCards(list);
            File folder = new File("report_cards");
            JOptionPane.showMessageDialog(this,
                    count + " report cards exported successfully to:\n" + folder.getAbsolutePath(),
                    "Batch Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error exporting report cards: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a student row from the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rollNo = tableModel.getValueAt(selectedRow, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Delete record for Roll No: " + rollNo + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                resultManager.deleteStudent(rollNo);
                refreshDashboard(txtSearch.getText());
                clearForm();
                txtReportPreview.setText("Record deleted. Class ranks and statistics recalculated.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error updating file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLoadSampleData() {
        try {
            resultManager.addOrUpdateStudent(new Student("CT201", "Aarav Sharma", "Computer Technology", new double[]{92, 88, 95, 91, 89}));
            resultManager.addOrUpdateStudent(new Student("CT202", "Priya Kulkarni", "Computer Technology", new double[]{85, 90, 84, 88, 92}));
            resultManager.addOrUpdateStudent(new Student("CT203", "Rohan Deshmukh", "Computer Technology", new double[]{76, 72, 79, 81, 74}));
            resultManager.addOrUpdateStudent(new Student("CT204", "Sneha Patil", "Computer Technology", new double[]{94, 96, 91, 95, 93}));
            resultManager.addOrUpdateStudent(new Student("CT205", "Vikram Joshi", "Computer Technology", new double[]{65, 35, 68, 70, 62}));
            refreshDashboard("");
            Student topper = resultManager.getStudents().get(0);
            txtReportPreview.setText(FileManager.generateReportCardText(topper, resultManager.getStudents().size()));
            JOptionPane.showMessageDialog(this, "5 sample student records loaded and ranked!", "Sample Data Loaded", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving sample data: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshDashboard(String query) {
        refreshTableOnly(query);
        updateKpiStats();
    }

    private void refreshTableOnly(String query) {
        tableModel.setRowCount(0);
        String q = query.trim().toLowerCase();
        for (Student s : resultManager.getStudents()) {
            if (q.isEmpty() || s.getRollNo().toLowerCase().contains(q) || s.getName().toLowerCase().contains(q)) {
                tableModel.addRow(new Object[]{
                    "#" + s.getRank(),
                    s.getRollNo(),
                    s.getName(),
                    s.getDepartment(),
                    String.format("%.1f", s.getTotalMarks()),
                    String.format("%.2f%%", s.getPercentage()),
                    String.format("%.2f", s.getCgpa()),
                    s.getGrade(),
                    s.getStatus()
                });
            }
        }
    }

    private void populateForm(Student s) {
        txtRollNo.setText(s.getRollNo());
        txtName.setText(s.getName());
        cmbDept.setSelectedItem(s.getDepartment());
        double[] marks = s.getMarks();
        for (int i = 0; i < marks.length; i++) {
            txtMarks[i].setText(String.valueOf(marks[i]));
        }
        updateLivePreview();
    }

    private void clearForm() {
        txtRollNo.setText("");
        txtName.setText("");
        cmbDept.setSelectedIndex(0);
        for (JTextField tf : txtMarks) {
            tf.setText("");
        }
        lblLiveTotal.setText("Total: 0 / 500");
        lblLivePercent.setText("Percent: 0.00%");
        lblLiveCgpa.setText("CGPA: 0.00");
        lblLiveGrade.setText("Grade: -");
        studentTable.clearSelection();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 9, 6, 9)
        ));
        return tf;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }
}
