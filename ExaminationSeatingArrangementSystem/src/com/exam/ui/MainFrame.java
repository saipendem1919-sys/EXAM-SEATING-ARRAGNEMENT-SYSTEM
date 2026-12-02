package com.exam.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    public MainFrame() {
        setTitle("Examination Seating Arrangement System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add screens
        mainPanel.add(new LoginPanel(this), "LOGIN");
        mainPanel.add(new DashboardPanel(this), "DASHBOARD");
        mainPanel.add(new StudentPanel(this), "STUDENT");
        mainPanel.add(new HallPanel(this), "HALL");
        mainPanel.add(new SubjectExamPanel(this), "EXAM");
        mainPanel.add(new SeatingPanel(this), "SEATING");
        mainPanel.add(new ReportPanel(this), "REPORT");

        add(mainPanel);
        showScreen("LOGIN");
    }

    public void showScreen(String name) {
        cardLayout.show(mainPanel, name);
    }
}