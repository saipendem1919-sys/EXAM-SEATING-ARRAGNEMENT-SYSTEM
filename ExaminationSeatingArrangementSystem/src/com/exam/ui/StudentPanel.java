package com.exam.ui;

import com.exam.dao.StudentDAO;
import com.exam.dao.SubjectExamDAO;
import com.exam.model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentPanel extends JPanel {

    private MainFrame mainFrame;

    private JTextField txtRoll;
    private JTextField txtName;
    private JTextField txtBranch;
    private JTextField txtSemester;

    private JComboBox<String> subjectCombo;

    private DefaultTableModel tableModel;

    private StudentDAO studentDAO=new StudentDAO();
    private SubjectExamDAO subjectDAO=new SubjectExamDAO();

    public StudentPanel(MainFrame mainFrame){

        this.mainFrame=mainFrame;

        setLayout(new BorderLayout());

        JButton back=new JButton("← Back");
        back.addActionListener(e->mainFrame.showScreen("DASHBOARD"));

        JLabel title=new JLabel("Student Management",JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,20));

        JPanel top=new JPanel(new BorderLayout());
        top.add(back,BorderLayout.WEST);
        top.add(title,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH);

        JPanel form=new JPanel(new GridLayout(5,2,10,10));

        txtRoll=new JTextField();
        txtName=new JTextField();
        txtBranch=new JTextField();
        txtSemester=new JTextField();

        subjectCombo=new JComboBox<>();

        form.add(new JLabel("Roll Number"));
        form.add(txtRoll);

        form.add(new JLabel("Name"));
        form.add(txtName);

        form.add(new JLabel("Branch"));
        form.add(txtBranch);

        form.add(new JLabel("Semester"));
        form.add(txtSemester);

        form.add(new JLabel("Subject"));
        form.add(subjectCombo);

        add(form,BorderLayout.WEST);

        JButton addBtn=new JButton("Add Student");
        JButton delBtn=new JButton("Delete Student");

        JPanel btnPanel=new JPanel();
        btnPanel.add(addBtn);
        btnPanel.add(delBtn);

        add(btnPanel,BorderLayout.SOUTH);

        tableModel=new DefaultTableModel();
        tableModel.addColumn("ID");
        tableModel.addColumn("Roll");
        tableModel.addColumn("Name");
        tableModel.addColumn("Branch");
        tableModel.addColumn("Semester");
        tableModel.addColumn("Subject");

        JTable table=new JTable(tableModel);

        add(new JScrollPane(table),BorderLayout.CENTER);

        loadSubjects();
        loadStudents();

        addBtn.addActionListener(e->{

            String selected=subjectCombo.getSelectedItem().toString();

            int subjectId=Integer.parseInt(selected.split("-")[0]);

            studentDAO.addStudent(
                    txtRoll.getText(),
                    txtName.getText(),
                    txtBranch.getText(),
                    Integer.parseInt(txtSemester.getText()),
                    subjectId
            );

            loadStudents();
        });

        delBtn.addActionListener(e->{

            int row=table.getSelectedRow();

            int id=Integer.parseInt(tableModel.getValueAt(row,0).toString());

            studentDAO.deleteStudent(id);

            loadStudents();
        });
    }

    private void loadSubjects(){

        subjectCombo.removeAllItems();

        List<Subject> list=subjectDAO.getSubjects();

        for(Subject s:list){

            subjectCombo.addItem(s.getSubjectId()+"-"+s.getSubjectCode());
        }
    }

    private void loadStudents(){

        tableModel.setRowCount(0);

        List<String[]> list=studentDAO.getStudents();

        for(String[] row:list){

            tableModel.addRow(row);
        }
    }
}