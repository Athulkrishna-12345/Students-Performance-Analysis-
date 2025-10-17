

package com.example.demo;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.awt.datatransfer.*;
import java.security.SecureRandom;
/**
 * StudentAnalysis.java
 * Modified minimally from the user's original file.
 * Changes:
 * - Teacher side: "Add Student" opens a form to add a student with multiple subject grades.
 * - Subjects available: Maths, OOPS, DS, DE, Ethics, TOC
 * - Grades entered as letters (A-F). Leaderboard is computed from average numeric scores:
 * A=100, B=90, C=80, D=70, E=60, F=50
 * - Student Details shows all grades per student.
 *
 * Copy this file into your NetBeans project (same package) and run.
 */
public class StudentAnalysis extends JFrame {
 private JPanel pages;
 private CardLayout cardLayout;
 private JPanel bottomNav;
 private String currentRole = null;
 private String currentUser = null;
 private String generatedCode = "";
 private java.util.List<Student> students = new ArrayList<>();
 // ===== Student class =====
 static class Student {
 String name;
 String rollNo;
 String regNo;
 String admNo;
 LinkedHashMap<String, String> grades = new LinkedHashMap<>(); // subject -> letter grade
 public Student(String name, String rollNo, String regNo, String admNo) {
 this.name = name;
 this.rollNo = rollNo;
 this.regNo = regNo;
 this.admNo = admNo;
 }
 public double getAverageScore() {
 if (grades.isEmpty()) return 0.0;
 double sum = 0.0;
 for (String g : grades.values()) {
 sum += letterToNumeric(g);
 }
 return sum / grades.size();
 }
 private static double letterToNumeric(String g) {
 if (g == null) return 0;
 switch (g.toUpperCase()) {
 case "A": return 100;
 case "B": return 90;
 case "C": return 80;
 case "D": return 70;
 case "E": return 60;
 case "F": return 50;
 default: return 0;
 }
 }
 }
 // ===== Sample notifications (unchanged) =====
 private java.util.List<String> notifications = Arrays.asList(
 "■ Exam Schedule — Midterm exams begin next Monday.",
 "■ Assignment 3 — Submit by Friday 6 PM.",
 "■■■■■ PTA Meeting — Rescheduled to Sept 2."
 );
 public StudentAnalysis() {
 setTitle("■ Student Performance Analysis");
 setSize(520, 640);
 setLocationRelativeTo(null);
 setDefaultCloseOperation(EXIT_ON_CLOSE);
 setLayout(new BorderLayout());
 // Background color for whole app
 getContentPane().setBackground(new Color(245, 248, 255));
 // Main pages container
 cardLayout = new CardLayout();
 pages = new JPanel(cardLayout);
 pages.setBackground(new Color(245, 248, 255));
 // Build pages
 pages.add(buildWelcomePage(), "welcome");
 pages.add(buildTeacherSetupPage(), "teacherSetup");
 pages.add(buildStudentSetupPage(), "studentSetup");
 pages.add(buildHomePage(), "home");
 pages.add(buildMorePage(), "more");
 pages.add(buildLeaderboardPage(), "leaderboard");
 pages.add(buildNotificationsPage(), "notifications");
 pages.add(buildFeedbackPage(), "feedback");
 pages.add(buildSettingsPage(), "settings");
 add(pages, BorderLayout.CENTER);
 // Bottom navigation
 bottomNav = buildBottomNav();
 bottomNav.setVisible(false);
 add(bottomNav, BorderLayout.SOUTH);
 }
 // ===== Welcome Page =====
 private JPanel buildWelcomePage() {
 JPanel panel = new JPanel();
 panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
 panel.setBackground(new Color(245, 248, 255));
 panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
 JLabel title = new JLabel("Welcome ■", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 26));
 title.setAlignmentX(Component.CENTER_ALIGNMENT);
 title.setForeground(new Color(33, 37, 41));
 JTextField nameField = createTextField("Full Name (optional)");
 JTextField emailField = createTextField("Email");
 JPasswordField passField = new JPasswordField();
 passField.setBorder(createRoundedBorder("Password"));
 // Role radio buttons
 JRadioButton student = new JRadioButton("Student");
 JRadioButton teacher = new JRadioButton("Teacher");
 styleRadio(student);
 styleRadio(teacher);
 ButtonGroup group = new ButtonGroup();
 group.add(student);
 group.add(teacher);
 JPanel rolePanel = new JPanel();
 rolePanel.setBackground(new Color(245, 248, 255));
 rolePanel.add(student);
 rolePanel.add(teacher);
 JButton loginBtn = createButton("Continue →", new Color(0, 123, 255));
 loginBtn.addActionListener(e -> {
 if (!student.isSelected() && !teacher.isSelected()) {
 info("Please select role.");
 return;
 }
 String name = nameField.getText().trim();
 String email = emailField.getText().trim();
 String pass = new String(passField.getPassword());
 if (email.isEmpty() || pass.isEmpty()) {
info("Enter email & password.");
 return;
 }
 currentRole = student.isSelected() ? "student" : "teacher";
 currentUser = name.isEmpty() ? "User" : name;
 if ("teacher".equals(currentRole)) {
 switchPage("teacherSetup");
 } else {
 switchPage("studentSetup");
 }
 });
 panel.add(title);
 panel.add(Box.createRigidArea(new Dimension(0, 20)));
 panel.add(nameField);
 panel.add(emailField);
 panel.add(passField);
 panel.add(rolePanel);
 panel.add(Box.createRigidArea(new Dimension(0, 10)));
 panel.add(loginBtn);
 return panel;
 }
 // ===== Teacher Setup Page =====
 private JPanel buildTeacherSetupPage() {
 JPanel panel = new JPanel();
 panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
 panel.setBackground(new Color(245, 248, 255));
 panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
 JLabel title = new JLabel("■■■ Teacher Setup", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 title.setAlignmentX(Component.CENTER_ALIGNMENT);
 JTextField deptField = createTextField("Department Name");
 JTextField batchField = createTextField("Batch Name");
 JTextField codeField = createTextField("Generated Code");
 codeField.setEditable(false);
JButton genBtn = createButton("Generate Code", new Color(0, 123, 255));
 JButton copyBtn = createButton("Copy Code", new Color(40, 167, 69));
 JButton proceedBtn = createButton("Proceed →", new Color(52, 152, 219));
 genBtn.addActionListener(e -> {
 generatedCode = generateCode(6);
 codeField.setText(generatedCode);
 });
 copyBtn.addActionListener(e -> {
 if (!generatedCode.isEmpty()) {
 StringSelection selection = new StringSelection(generatedCode);
 Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
 info("Code copied to clipboard: " + generatedCode);
 } else {
 info("Generate code first.");
 }
 });
 proceedBtn.addActionListener(e -> {
 String dept = deptField.getText().trim();
 String batch = batchField.getText().trim();
 if (dept.isEmpty() || batch.isEmpty() || generatedCode.isEmpty()) {
 info("Please fill all fields and generate code.");
 return;
 }
 buildDynamicHome();
 bottomNav.setVisible(true);
 switchPage("home");
 });
 panel.add(title);
 panel.add(Box.createRigidArea(new Dimension(0, 20)));
 panel.add(deptField);
 panel.add(batchField);
 panel.add(codeField);
 panel.add(Box.createRigidArea(new Dimension(0, 10)));
 panel.add(genBtn);
 panel.add(copyBtn);
 panel.add(Box.createRigidArea(new Dimension(0, 10)));
 panel.add(proceedBtn);
 return panel;
 }
 // ===== Student Setup Page =====
 private JPanel buildStudentSetupPage() {
 JPanel panel = new JPanel();
 panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
 panel.setBackground(new Color(245, 248, 255));
 panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
 JLabel title = new JLabel("■ Student Setup", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 title.setAlignmentX(Component.CENTER_ALIGNMENT);
 JTextField codeInput = createTextField("Enter Class Code");
 codeInput.setMaximumSize(new Dimension(200, 30)); // Set width to 200px, height to 30px
 JButton proceedBtn = createButton("Proceed →", new Color(52, 152, 219));
 proceedBtn.addActionListener(e -> {
 String enteredCode = codeInput.getText().trim();
 if (enteredCode.isEmpty()) {
 info("Enter code to proceed.");
 return;
 }
 buildDynamicHome();
 bottomNav.setVisible(true);
 switchPage("home");
 });
 panel.add(title);
 panel.add(Box.createRigidArea(new Dimension(0, 20)));
 panel.add(codeInput);
 panel.add(Box.createRigidArea(new Dimension(0, 10)));
 panel.add(proceedBtn);
 return panel;
 }
 // ===== Home Page =====
private JPanel homePanel;
 private JPanel homeGrid;
 private JPanel buildHomePage() {
 homePanel = new JPanel(new BorderLayout());
 homePanel.setBackground(new Color(245, 248, 255));
 JLabel title = new JLabel("■ Home", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 title.setForeground(new Color(33, 37, 41));
 homePanel.add(title, BorderLayout.NORTH);
 homeGrid = new JPanel(new GridLayout(0, 2, 15, 15));
 homeGrid.setBackground(new Color(245, 248, 255));
 homeGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 homePanel.add(new JScrollPane(homeGrid), BorderLayout.CENTER);
 return homePanel;
 }
 private void buildDynamicHome() {
 homeGrid.removeAll();
 if ("student".equals(currentRole)) {
 addCard(homeGrid, "■ My Scores", () -> info("Scores coming soon"));
 addCard(homeGrid, "■ Attendance", () -> info("Attendance coming soon"));
 addCard(homeGrid, "■ Report", () -> info("Report coming soon"));
 addCard(homeGrid, "■ Assignments", () -> info("Assignments coming soon"));
 addCard(homeGrid, "■ Announcements", () -> switchPage("notifications"));
 addCard(homeGrid, "■ Leaderboard", () -> switchPage("leaderboard"));
 } else {
 addCard(homeGrid, "■ Add Student", () -> showAddStudentForm());
 addCard(homeGrid, "■ Student Details", () -> showStudentDetails());
 addCard(homeGrid, "■ Announcements", () -> info("Create announcements"));
 addCard(homeGrid, "■ Performance", () -> info("Analytics coming soon"));
 addCard(homeGrid, "■ Manage Classes", () -> info("Manage Classes coming soon"));
 addCard(homeGrid, "■ Notifications", () -> switchPage("notifications"));
 }
 homeGrid.revalidate();
 homeGrid.repaint();
 }
// ===== Add Student Form =====
 private void showAddStudentForm() {
 JPanel panel = new JPanel();
 panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
 panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 panel.setBackground(new Color(245,248,255));
 JTextField nameField = createTextField("Name");
 JTextField rollField = createTextField("Roll No");
 JTextField regField = createTextField("Reg No");
 JTextField admField = createTextField("Adm No");
 // Subjects list and grade selection
 String[] subjects = {"Maths","OOPS","DS","DE","Ethics","TOC"};
 JComboBox<String> subjectBox = new JComboBox<>(subjects);
 String[] gradeLetters = {"A","B","C","D","E","F"};
 JComboBox<String> gradeBox = new JComboBox<>(gradeLetters);
 DefaultListModel<String> addedModel = new DefaultListModel<>();
 JList<String> addedList = new JList<>(addedModel);
 addedList.setVisibleRowCount(6);
 JButton addGradeBtn = createButton("Add Subject Grade", new Color(0,123,255));
 addGradeBtn.addActionListener(e -> {
 String subj = (String)subjectBox.getSelectedItem();
 String grade = (String)gradeBox.getSelectedItem();
 // prevent duplicate subject entries
 for (int i=0;i<addedModel.size();i++) {
 if (addedModel.get(i).startsWith(subj + " :")) {
 info("Grade for " + subj + " already added.");
 return;
 }
 }
 addedModel.addElement(subj + " : " + grade);
 });
 JButton removeGradeBtn = createButton("Remove Selected Grade", new
 Color(220,53,69));
 removeGradeBtn.addActionListener(e -> {
 int idx = addedList.getSelectedIndex();
 if (idx >= 0) addedModel.remove(idx);
 });
 JButton saveBtn = createButton("Save Student", new Color(40,167,69));
 saveBtn.addActionListener(e -> {
 String name = nameField.getText().trim();
 String roll = rollField.getText().trim();
 String reg = regField.getText().trim();
 String adm = admField.getText().trim();
 if (name.isEmpty() || roll.isEmpty() || reg.isEmpty() || adm.isEmpty()) {
 info("Fill all student fields.");
 return;
 }
 // duplicate roll check
 for (Student ex : students) {
 if (ex.rollNo.equalsIgnoreCase(roll)) {
 info("Student with this roll no already exists.");
 return;
 }
 }
 Student s = new Student(name, roll, reg, adm);
 for (int i=0;i<addedModel.size();i++) {
 String entry = addedModel.get(i);
 String[] parts = entry.split(" : ");
 if (parts.length == 2) {
 s.grades.put(parts[0], parts[1]);
 }
 }
 students.add(s);
 info("Student added: " + name);
 buildDynamicHome();
 switchPage("home");
 });
// Layout components
 JPanel top = new JPanel(new GridLayout(4,1,5,5));
 top.setBackground(new Color(245,248,255));
 top.add(nameField);
 top.add(rollField);
 top.add(regField);
 top.add(admField);
 JPanel mid = new JPanel(new FlowLayout(FlowLayout.LEFT));
 mid.setBackground(new Color(245,248,255));
 mid.add(new JLabel("Subject:"));
 mid.add(subjectBox);
 mid.add(new JLabel("Grade:"));
 mid.add(gradeBox);
 mid.add(addGradeBtn);
 mid.add(removeGradeBtn);
 JPanel listPanel = new JPanel(new BorderLayout());
 listPanel.setBackground(new Color(245,248,255));
 listPanel.setBorder(BorderFactory.createTitledBorder("Added Subject Grades"));
 listPanel.add(new JScrollPane(addedList), BorderLayout.CENTER);
 panel.add(top);
 panel.add(Box.createRigidArea(new Dimension(0,10)));
 panel.add(mid);
 panel.add(Box.createRigidArea(new Dimension(0,10)));
 panel.add(listPanel);
 panel.add(Box.createRigidArea(new Dimension(0,10)));
 panel.add(saveBtn);
 pages.add(panel, "addStudentForm");
 switchPage("addStudentForm");
 }
 // ===== Student Details =====
 private void showStudentDetails() {
 JPanel panel = new JPanel(new BorderLayout());
 panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 panel.setBackground(new Color(245,248,255));
 JLabel title = new JLabel("■ Student Details", SwingConstants.CENTER);
  title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 panel.add(title, BorderLayout.NORTH);
 DefaultListModel<String> model = new DefaultListModel<>();
 for (Student s : students) {
 model.addElement(s.name + " (" + s.rollNo + ")");
 }
 JList<String> list = new JList<>(model);
 list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
 JTextArea detailsArea = new JTextArea(10, 20);
 detailsArea.setEditable(false);
 detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
 list.addListSelectionListener(e -> {
 if (!e.getValueIsAdjusting()) {
 int idx = list.getSelectedIndex();
 if (idx >= 0 && idx < students.size()) {
 Student s = students.get(idx);
 StringBuilder sb = new StringBuilder();
 sb.append("Name: ").append(s.name).append("\n");
 sb.append("Roll No: ").append(s.rollNo).append("\n");
 sb.append("Reg No: ").append(s.regNo).append("\n");
 sb.append("Adm No: ").append(s.admNo).append("\n\n");
 sb.append("Grades:\n");
 s.grades.forEach((sub, grade) -> sb.append(sub).append(": ").append(grade).append("\n"));
 sb.append("\nAverage Score: ").append(String.format("%.2f", s.getAverageScore()));
 detailsArea.setText(sb.toString());
 }
 }
 });
 
 JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(list), new JScrollPane(detailsArea));
 split.setDividerLocation(180);
panel.add(split, BorderLayout.CENTER);
 JButton back = createButton("← Back", new Color(108,117,125));
 back.addActionListener(ae -> switchPage("home"));
 JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
 bottom.setBackground(new Color(245,248,255));
 bottom.add(back);
 panel.add(bottom, BorderLayout.SOUTH);
 pages.add(panel, "studentDetails");
 switchPage("studentDetails");
 }
 // ===== More Page =====
 private JPanel buildMorePage() {
 JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
 panel.setBackground(new Color(245, 248, 255));
 panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
 addCard(panel, "■ Leaderboard", () -> switchPage("leaderboard"));
 addCard(panel, "■ Notifications", () -> switchPage("notifications"));
 return panel;
 }
 // ===== Leaderboard Page =====
 private JPanel buildLeaderboardPage() {
 JPanel panel = new JPanel(new BorderLayout());
 panel.setBackground(new Color(245, 248, 255));
 JLabel title = new JLabel("■ Leaderboard", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 panel.add(title, BorderLayout.NORTH);
 // sort students by average score desc and take top 5
 java.util.List<Student> sorted = new ArrayList<>(students);
 sorted.sort((a,b) -> Double.compare(b.getAverageScore(), a.getAverageScore()));
 DefaultListModel<String> model = new DefaultListModel<>();
 int count = 0;
 for (Student s : sorted) {
 if (count >= 5) break;
 model.addElement((count+1) + ". " + s.name + " — Avg: " + String.format("%.2f",
 s.getAverageScore()));
 count++;
 }
 if (model.isEmpty()) {
 model.addElement("No students yet. Add students from the home screen.");
 }
 JList<String> list = new JList<>(model);
 list.setFont(new Font("Segoe UI", Font.PLAIN, 16));
 list.setBorder(new EmptyBorder(10,10,10,10));
 panel.add(new JScrollPane(list), BorderLayout.CENTER);
 JButton back = createButton("← Back", new Color(108,117,125));
 back.addActionListener(e -> switchPage("home"));
 JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
 bottom.setBackground(new Color(245,248,255));
 bottom.add(back);
 panel.add(bottom, BorderLayout.SOUTH);
 return panel;
 }
 // ===== Notifications Page =====
 private JPanel buildNotificationsPage() {
 JPanel panel = new JPanel(new BorderLayout());
 panel.setBackground(new Color(245, 248, 255));
 JLabel title = new JLabel("■ Notifications", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 panel.add(title, BorderLayout.NORTH);
 DefaultListModel<String> model = new DefaultListModel<>();
 notifications.forEach(model::addElement);
 JList<String> list = new JList<>(model);
 list.setFont(new Font("Segoe UI", Font.PLAIN, 15));
 list.setBorder(new EmptyBorder(10,10,10,10));
 panel.add(new JScrollPane(list), BorderLayout.CENTER);
 return panel;
 }
 // ===== Feedback Page =====
private JPanel buildFeedbackPage() {
 JPanel panel = new JPanel(new BorderLayout());
 panel.setBackground(new Color(245, 248, 255));
 JLabel title = new JLabel("■ Feedback", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 panel.add(title, BorderLayout.NORTH);
 JTextArea input = new JTextArea(5, 20);
 input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
 input.setBorder(createRoundedBorder("Write your feedback..."));
 JButton sendBtn = createButton("Send Feedback", new Color(0, 123, 255));
 JPanel inputPanel = new JPanel(new BorderLayout());
 inputPanel.setBackground(new Color(245, 248, 255));
 inputPanel.add(new JScrollPane(input), BorderLayout.CENTER);
 inputPanel.add(sendBtn, BorderLayout.SOUTH);
 panel.add(inputPanel, BorderLayout.CENTER);
 sendBtn.addActionListener(e -> {
 String text = input.getText().trim();
 if (text.isEmpty()) {
 info("Write feedback first.");
 return;
 }
 info("■ Feedback sent: " + text);
 input.setText("");
 });
 return panel;
 }
 // ===== Settings Page =====
 private JPanel buildSettingsPage() {
 JPanel panel = new JPanel();
 panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
 panel.setBackground(new Color(245, 248, 255));
 JLabel title = new JLabel("■■ Settings", SwingConstants.CENTER);
 title.setFont(new Font("Segoe UI", Font.BOLD, 22));
 title.setAlignmentX(Component.CENTER_ALIGNMENT);
 JButton profileBtn = createButton("Edit Profile", new Color(100, 149, 237));
JButton logoutBtn = createButton("■ Logout", new Color(220, 53, 69));
 profileBtn.addActionListener(e -> info("Profile editing coming soon"));
 logoutBtn.addActionListener(e -> {
 currentUser = null;
 currentRole = null;
 generatedCode = "";
 bottomNav.setVisible(false);
 switchPage("welcome");
 });
 panel.add(title);
 panel.add(Box.createRigidArea(new Dimension(0, 20)));
 panel.add(profileBtn);
 panel.add(Box.createRigidArea(new Dimension(0, 10)));
 panel.add(logoutBtn);
 return panel;
 }
 // ===== Bottom Navigation =====
 private JPanel buildBottomNav() {
 JPanel nav = new JPanel(new GridLayout(1, 4));
 nav.setBackground(new Color(230, 236, 245));
 nav.setBorder(new EmptyBorder(10, 10, 10, 10));
 JButton home = createButton("■ Home", new Color(52, 152, 219));
 JButton more = createButton("■ More", new Color(40, 167, 69));
 JButton feedback = createButton("■ Feedback", new Color(255, 193, 7));
 JButton settings = createButton("■■ Settings", new Color(108, 117, 125));
 home.addActionListener(e -> switchPage("home"));
 more.addActionListener(e -> switchPage("more"));
 feedback.addActionListener(e -> switchPage("feedback"));
 settings.addActionListener(e -> switchPage("settings"));
 nav.add(home);
 nav.add(more);
 nav.add(feedback);
 nav.add(settings);
 return nav;
 }
 // ===== Helpers =====
 private void addCard(JPanel parent, String text, Runnable action) {
 JButton btn = createButton(text, new Color(230, 240, 255));
 btn.setForeground(new Color(33, 37, 41));
 btn.addActionListener(e -> action.run());
 parent.add(btn);
 }
 private JTextField createTextField(String placeholder) {
 JTextField field = new JTextField();
 field.setBorder(createRoundedBorder(placeholder));
 return field;
 }
 private JButton createButton(String text, Color bg) {
 JButton btn = new JButton(text);
 btn.setFocusPainted(false);
 btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
 btn.setBackground(bg);
 btn.setForeground(Color.WHITE);
 btn.setBorder(new EmptyBorder(10, 15, 10, 15));
 btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
 return btn;
 }
 private void styleRadio(JRadioButton radio) {
 radio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
 radio.setBackground(new Color(245, 248, 255));
 }
 private Border createRoundedBorder(String title) {
 return BorderFactory.createTitledBorder(
 new LineBorder(new Color(200, 200, 200), 1, true),
 title,
 TitledBorder.LEADING,
 TitledBorder.TOP,
 new Font("Segoe UI", Font.PLAIN, 12),
 new Color(120, 120, 120)
 );
 }
 private void switchPage(String name) {
 // If leaderboard requested, (re)create it so it reflects current students
 if ("leaderboard".equals(name)) {
 pages.add(buildLeaderboardPage(), "leaderboard");
 }
 cardLayout.show(pages, name);
 }
 private void info(String msg) {
 JOptionPane.showMessageDialog(this, msg);
 }
 private String generateCode(int length) {
 String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
 SecureRandom random = new SecureRandom();
 StringBuilder sb = new StringBuilder();
 for (int i = 0; i < length; i++) {
 sb.append(chars.charAt(random.nextInt(chars.length())));
 }
 return sb.toString();
 }
 // ===== Main =====
 public static void main(String[] args) {
 SwingUtilities.invokeLater(() -> new StudentAnalysis().setVisible(true));
 }
}