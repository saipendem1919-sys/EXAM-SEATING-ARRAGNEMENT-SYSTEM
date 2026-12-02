package com.exam.ui;

import com.exam.dao.SubjectExamDAO;
import com.exam.model.Exam;
import com.exam.model.Subject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class SubjectExamPanel extends JPanel {

    private MainFrame mainFrame;

    private JTextField txtCode;
    private JTextField txtName;
    private JTextField txtSemester;

    private JTextField txtExamDate;

    private JComboBox<String> subjectCombo;
    private JComboBox<String> sessionCombo;

    private DefaultTableModel tableModel;

    private SubjectExamDAO dao = new SubjectExamDAO();

    public SubjectExamPanel(MainFrame mainFrame){

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        JButton back = new JButton("← Back");
        back.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        JLabel title = new JLabel("Subject & Exam Management", JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,20));

        JPanel top = new JPanel(new BorderLayout());
        top.add(back,BorderLayout.WEST);
        top.add(title,BorderLayout.CENTER);

        add(top,BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6,2,10,10));

        txtCode = new JTextField();
        txtName = new JTextField();
        txtSemester = new JTextField();

        subjectCombo = new JComboBox<>();

        txtExamDate = new JTextField();

        sessionCombo = new JComboBox<>(new String[]{"FN","AN"});

        form.add(new JLabel("Subject Code"));
        form.add(txtCode);

        form.add(new JLabel("Subject Name"));
        form.add(txtName);

        form.add(new JLabel("Semester"));
        form.add(txtSemester);

        form.add(new JLabel("Select Subject"));
        form.add(subjectCombo);

        form.add(new JLabel("Exam Date (YYYY-MM-DD)"));
        form.add(txtExamDate);

        form.add(new JLabel("Session"));
        form.add(sessionCombo);

        add(form,BorderLayout.WEST);

        JButton btnAddSubject = new JButton("Add Subject");
        JButton btnCreateExam = new JButton("Create Exam");
        JButton btnDelete = new JButton("Delete Exam");

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnAddSubject);
        btnPanel.add(btnCreateExam);
        btnPanel.add(btnDelete);

        add(btnPanel,BorderLayout.SOUTH);

        tableModel = new DefaultTableModel();
        tableModel.addColumn("Exam ID");
        tableModel.addColumn("Subject Code");
        tableModel.addColumn("Subject Name");
        tableModel.addColumn("Semester");
        tableModel.addColumn("Date");
        tableModel.addColumn("Session");

        JTable table = new JTable(tableModel);

        add(new JScrollPane(table),BorderLayout.CENTER);

        loadSubjects();
        loadExams();

        btnAddSubject.addActionListener(e -> {

    if(txtCode.getText().isEmpty() ||
       txtName.getText().isEmpty() ||
       txtSemester.getText().isEmpty()){

        JOptionPane.showMessageDialog(this,"Please fill all fields");
        return;
    }

    Subject s = new Subject();

    s.setSubjectCode(txtCode.getText());
    s.setSubjectName(txtName.getText());
    s.setSemester(Integer.parseInt(txtSemester.getText()));

    dao.addSubject(s);

    JOptionPane.showMessageDialog(this,"Subject Added Successfully");

    loadSubjects();
    loadExams();

    txtCode.setText("");
    txtName.setText("");
    txtSemester.setText("");
});

       btnCreateExam.addActionListener(e -> {

    if(subjectCombo.getSelectedItem() == null){
        JOptionPane.showMessageDialog(this,"Select Subject");
        return;
    }

    String selected = subjectCombo.getSelectedItem().toString();

    int subjectId = Integer.parseInt(selected.split(" - ")[0]);

    Exam exam = new Exam();

    exam.setSubjectId(subjectId);
    exam.setExamDate(Date.valueOf(txtExamDate.getText()));
    exam.setSession(sessionCombo.getSelectedItem().toString());

    dao.addExam(exam);

    JOptionPane.showMessageDialog(this,"Exam Created Successfully");

    loadExams();
});

       btnDelete.addActionListener(e -> {

    int row = table.getSelectedRow();

    if(row == -1){
        JOptionPane.showMessageDialog(this,"Select exam to delete");
        return;
    }

    int id = Integer.parseInt(tableModel.getValueAt(row,0).toString());

    dao.deleteExam(id);

    JOptionPane.showMessageDialog(this,"Exam Deleted");

    loadExams();
});
    }

   private void loadSubjects() {

    subjectCombo.removeAllItems();

    List<Subject> list = dao.getSubjects();

    for (Subject s : list) {
        subjectCombo.addItem(s.getSubjectId() + " - " + s.getSubjectCode() + " - " + s.getSubjectName());
    }
}

    private void loadExams(){

        tableModel.setRowCount(0);

        List<String[]> exams = dao.getExamDetails();

        for(String[] e : exams){

            tableModel.addRow(e);
        }
    }
}