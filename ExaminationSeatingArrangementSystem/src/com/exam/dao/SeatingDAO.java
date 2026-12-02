package com.exam.dao;

import com.exam.util.DBConnection;

import java.sql.*;
import java.util.*;

public class SeatingDAO {

    // =========================
    // GENERATE SEATING BY DATE
    // =========================
    public void generateSeatingByDate(String examDate) {

        try (Connection con = DBConnection.getConnection()) {

            Map<Integer, List<String>> examStudents = new LinkedHashMap<>();

            // STEP 1: Get exams for selected date
            String examSql = "SELECT exam_id, subject_id FROM exams WHERE exam_date = ?";
            PreparedStatement psExam = con.prepareStatement(examSql);
            psExam.setString(1, examDate);
            ResultSet examRs = psExam.executeQuery();

            while (examRs.next()) {
                int examId = examRs.getInt("exam_id");
                int subjectId = examRs.getInt("subject_id");

                List<String> students = new ArrayList<>();

                String stuSql = "SELECT roll_number FROM students WHERE subject_id = ? ORDER BY roll_number";
                PreparedStatement psStu = con.prepareStatement(stuSql);
                psStu.setInt(1, subjectId);
                ResultSet stuRs = psStu.executeQuery();

                while (stuRs.next()) {
                    students.add(stuRs.getString("roll_number"));
                }

                examStudents.put(examId, students);
            }

            // STEP 2: MIX STUDENTS (ROUND ROBIN)
            List<Object[]> finalOrder = new ArrayList<>();

            boolean studentsLeft = true;
            int index = 0;

            while (studentsLeft) {
                studentsLeft = false;

                for (Map.Entry<Integer, List<String>> entry : examStudents.entrySet()) {
                    int examId = entry.getKey();
                    List<String> list = entry.getValue();

                    if (index < list.size()) {
                        finalOrder.add(new Object[]{examId, list.get(index)});
                        studentsLeft = true;
                    }
                }

                index++;
            }

            // STEP 3: DELETE OLD GENERATED SEATING FOR THIS DATE
            String deleteSql =
                    "DELETE FROM seating_generation " +
                    "WHERE exam_id IN (SELECT exam_id FROM exams WHERE exam_date = ?)";

            PreparedStatement psDelete = con.prepareStatement(deleteSql);
            psDelete.setString(1, examDate);
            psDelete.executeUpdate();

            // STEP 4: GET HALLS
            String hallSql = "SELECT hall_number, capacity FROM exam_halls ORDER BY hall_number";
            PreparedStatement psHall = con.prepareStatement(hallSql);
            ResultSet hallRs = psHall.executeQuery();

            int studentIndex = 0;

            while (hallRs.next() && studentIndex < finalOrder.size()) {
                String hallNo = hallRs.getString("hall_number");
                int capacity = hallRs.getInt("capacity");

                for (int seat = 1; seat <= capacity && studentIndex < finalOrder.size(); seat++) {
                    int examId = (Integer) finalOrder.get(studentIndex)[0];
                    String studentRollNo = (String) finalOrder.get(studentIndex)[1];
                    String seatNo = String.valueOf(seat);

                    String insertSql =
                            "INSERT INTO seating_generation " +
                            "(student_rollno, exam_id, hall_no, seat_no) " +
                            "VALUES (?, ?, ?, ?)";

                    PreparedStatement psInsert = con.prepareStatement(insertSql);
                    psInsert.setString(1, studentRollNo);
                    psInsert.setInt(2, examId);
                    psInsert.setString(3, hallNo);
                    psInsert.setString(4, seatNo);

                    psInsert.executeUpdate();
                    psInsert.close();

                    studentIndex++;
                }
            }

            psExam.close();
            examRs.close();
            psDelete.close();
            psHall.close();
            hallRs.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================================
    // FETCH SEATING REPORT FOR DISPLAY
    // ==================================
    public List<String[]> getSeatingReport() {

        List<String[]> list = new ArrayList<>();

        String sql =
                "SELECT student_rollno, exam_id, hall_no, seat_no " +
                "FROM seating_generation " +
                "ORDER BY hall_no, CAST(seat_no AS UNSIGNED)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String roll = rs.getString("student_rollno");
                String exam = rs.getString("exam_id");
                String hall = rs.getString("hall_no");
                String seat = rs.getString("seat_no");

                list.add(new String[]{roll, exam, hall, seat});
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}