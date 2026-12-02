package com.exam.ui;

import com.exam.dao.ExamHallDAO;
import com.exam.model.ExamHall;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HallPanel extends JPanel {

    private MainFrame mainFrame;

    private JTextField txtHallNumber;
    private JTextField txtCapacity;

    private JTable hallTable;
    private DefaultTableModel tableModel;

    private ExamHallDAO hallDAO = new ExamHallDAO();

    public HallPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        // Top panel
        JButton btnBack = new JButton("← Back");
        btnBack.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        JLabel title = new JLabel("Hall Management", JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,20));

        JPanel top = new JPanel(new BorderLayout());
        top.add(btnBack,BorderLayout.WEST);
        top.add(title,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH);

        // Form Panel
        JPanel form = new JPanel(new GridLayout(2,2,10,10));

        txtHallNumber = new JTextField();
        txtCapacity = new JTextField();

        form.add(new JLabel("Hall Number"));
        form.add(txtHallNumber);
        form.add(new JLabel("Capacity"));
        form.add(txtCapacity);

        add(form,BorderLayout.WEST);

        // Buttons
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);

        add(btnPanel,BorderLayout.SOUTH);

        // Table
        tableModel = new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("Hall Number");
        tableModel.addColumn("Capacity");

        hallTable = new JTable(tableModel);

        add(new JScrollPane(hallTable),BorderLayout.CENTER);

        loadHallData();

        // Add
       btnAdd.addActionListener(e -> {

    String hallNumber = txtHallNumber.getText();
    String capacityText = txtCapacity.getText();

    if(hallNumber.isEmpty() || capacityText.isEmpty()) {

        JOptionPane.showMessageDialog(this,
                "Please fill all fields!");

        return;
    }

    try {

        int capacity = Integer.parseInt(capacityText);

        ExamHall hall = new ExamHall();
        hall.setHallNumber(hallNumber);
        hall.setCapacity(capacity);

        hallDAO.addHall(hall);

        loadHallData();

        txtHallNumber.setText("");
        txtCapacity.setText("");

    } catch(NumberFormatException ex) {

        JOptionPane.showMessageDialog(this,
                "Capacity must be a number!");
    }
});

        // Delete
        btnDelete.addActionListener(e -> {

    int row = hallTable.getSelectedRow();

    if(row == -1) {

        JOptionPane.showMessageDialog(this,
                "Please select a row to delete!");

        return;
    }

    int id = (int) tableModel.getValueAt(row,0);

    hallDAO.deleteHall(id);

    loadHallData();
});

        // Update
        btnUpdate.addActionListener(e -> {

    int row = hallTable.getSelectedRow();

    if(row == -1) {

        JOptionPane.showMessageDialog(this,
                "Please select a row to update!");

        return;
    }

    try {

        ExamHall hall = new ExamHall();

        hall.setHallId((int)tableModel.getValueAt(row,0));
        hall.setHallNumber(txtHallNumber.getText());
        hall.setCapacity(Integer.parseInt(txtCapacity.getText()));

        hallDAO.updateHall(hall);

        loadHallData();

    } catch(NumberFormatException ex) {

        JOptionPane.showMessageDialog(this,
                "Capacity must be a number!");
    }
});
    }

    private void loadHallData() {

        tableModel.setRowCount(0);

        List<ExamHall> halls = hallDAO.getAllHalls();

        for(ExamHall h : halls) {

            tableModel.addRow(new Object[]{
                    h.getHallId(),
                    h.getHallNumber(),
                    h.getCapacity()
            });
        }
    }
}