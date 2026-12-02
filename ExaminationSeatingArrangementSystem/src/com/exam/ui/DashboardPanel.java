package com.exam.ui;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    public DashboardPanel(MainFrame frame) {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Admin Dashboard", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 15, 15));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        JButton btnStudent = new JButton("Student Management");
        JButton btnHall = new JButton("Hall Management");
        JButton btnExam = new JButton("Exam Management");
        JButton btnSeating = new JButton("Seating Arrangement");
        JButton btnReport = new JButton("Reports");
        JButton btnLogout = new JButton("Logout");

        btnStudent.addActionListener(e -> frame.showScreen("STUDENT"));
        btnHall.addActionListener(e -> frame.showScreen("HALL"));
        btnExam.addActionListener(e -> frame.showScreen("EXAM"));
        btnSeating.addActionListener(e -> frame.showScreen("SEATING"));
        btnReport.addActionListener(e -> frame.showScreen("REPORT"));
        btnLogout.addActionListener(e -> frame.showScreen("LOGIN"));

        menuPanel.add(btnStudent);
        menuPanel.add(btnHall);
        menuPanel.add(btnExam);
        menuPanel.add(btnSeating);
        menuPanel.add(btnReport);
        menuPanel.add(btnLogout);

        add(menuPanel, BorderLayout.CENTER);
    }
}