package com.exam.ui;

import com.exam.exception.InvalidDataException;
import com.exam.model.SeatingAllocation;
import com.exam.service.SeatingService;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileOutputStream;
import java.util.List;

public class ReportPanel extends JPanel {

    private MainFrame mainFrame;
    private DefaultTableModel tableModel;
    private SeatingService seatingService = new SeatingService();

    public ReportPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());

        JButton back = new JButton("← Back");
        back.addActionListener(e -> mainFrame.showScreen("DASHBOARD"));

        JLabel title = new JLabel("Seating Generation Report", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(back, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel();
        tableModel.addColumn("Student Roll No");
        tableModel.addColumn("Exam ID");
        tableModel.addColumn("Hall No");
        tableModel.addColumn("Seat No");

        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        JButton exportPdfBtn = new JButton("Export PDF");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshBtn);
        bottomPanel.add(exportPdfBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadSeating());

        exportPdfBtn.addActionListener(e -> exportPDF());

        loadSeating();
    }

    private void loadSeating() {
        tableModel.setRowCount(0);

        try {
            List<SeatingAllocation> list = seatingService.getSeatingReport();

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No seating data available.",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            for (SeatingAllocation allocation : list) {
                tableModel.addRow(new Object[]{
                        allocation.getStudentRollNo(),
                        allocation.getExamId(),
                        allocation.getHallNo(),
                        allocation.getSeatNo()
                });
            }

        } catch (InvalidDataException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unexpected error while loading report: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void exportPDF() {
        try {
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No seating data available to export.",
                        "Info",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showSaveDialog(this);

            if (option == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();

                if (!filePath.toLowerCase().endsWith(".pdf")) {
                    filePath += ".pdf";
                }

                Document document = new Document();

                PdfWriter.getInstance(document, new FileOutputStream(filePath));

                document.open();

                Paragraph heading = new Paragraph(
                        "Seating Generation Report",
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)
                );
                heading.setAlignment(Element.ALIGN_CENTER);
                document.add(heading);
                document.add(new Paragraph(" "));

                PdfPTable pdfTable = new PdfPTable(tableModel.getColumnCount());
                pdfTable.setWidthPercentage(100);

                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    PdfPCell cell = new PdfPCell(new Phrase(tableModel.getColumnName(i)));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    pdfTable.addCell(cell);
                }

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        Object value = tableModel.getValueAt(i, j);
                        pdfTable.addCell(value == null ? "" : value.toString());
                    }
                }

                document.add(pdfTable);
                document.close();

                JOptionPane.showMessageDialog(
                        this,
                        "PDF exported successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error exporting PDF: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}