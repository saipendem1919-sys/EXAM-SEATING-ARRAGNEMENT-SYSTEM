package com.exam.ui;

import com.exam.exception.CapacityExceededException;
import com.exam.exception.InvalidDataException;
import com.exam.model.SeatingAllocation;
import com.exam.service.SeatingService;
import com.exam.util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class SeatingPanel extends JPanel {

    private MainFrame mainFrame;
    private JComboBox<String> dateCombo;
    private SeatingService seatingService = new SeatingService();

    public SeatingPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        JButton back = new JButton("← Back");
        back.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        JLabel title = new JLabel("Seating Generation", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(back, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        dateCombo = new JComboBox<>();
        loadExamDates();

        JButton generateBtn = new JButton("Generate Seating");
        JButton refreshBtn = new JButton("Refresh Dates");

        JPanel centerPanel = new JPanel();
        centerPanel.add(new JLabel("Select Exam Date:"));
        centerPanel.add(dateCombo);
        centerPanel.add(generateBtn);
        centerPanel.add(refreshBtn);

        add(centerPanel, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> generateSeating());

        refreshBtn.addActionListener(e -> loadExamDates());
    }

    private void loadExamDates() {
        dateCombo.removeAllItems();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT DISTINCT exam_date FROM exams ORDER BY exam_date");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dateCombo.addItem(rs.getString("exam_date"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load exam dates: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void generateSeating() {
        try {
            Object selected = dateCombo.getSelectedItem();

            if (selected == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select an exam date.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String selectedDate = selected.toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Existing seating for this date will be replaced.\nDo you want to continue?",
                    "Confirm Seating Generation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            List<SeatingAllocation> generated = seatingService.generateSeatingByDate(selectedDate);

            JOptionPane.showMessageDialog(
                    this,
                    "Seating generated successfully.\nTotal records: " + generated.size(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (InvalidDataException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Data",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (CapacityExceededException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Capacity Exceeded",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unexpected error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}