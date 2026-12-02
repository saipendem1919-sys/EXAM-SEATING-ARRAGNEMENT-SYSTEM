package com.exam.dao;

import com.exam.model.Subject;
import com.exam.model.Exam;
import com.exam.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectExamDAO {

    public void addSubject(Subject subject) {

        String sql = "INSERT INTO subjects(subject_code,subject_name,semester) VALUES(?,?,?)";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getSemester());

            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public List<Subject> getSubjects(){

        List<Subject> list = new ArrayList<>();

        String sql = "SELECT * FROM subjects";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

            while(rs.next()){

                Subject s = new Subject();

                s.setSubjectId(rs.getInt("subject_id"));
                s.setSubjectCode(rs.getString("subject_code"));
                s.setSubjectName(rs.getString("subject_name"));
                s.setSemester(rs.getInt("semester"));

                list.add(s);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }

    public void addExam(Exam exam){

        String sql = "INSERT INTO exams(subject_id,exam_date,session) VALUES(?,?,?)";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setInt(1, exam.getSubjectId());
            ps.setDate(2, exam.getExamDate());
            ps.setString(3, exam.getSession());

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public List<String[]> getExamDetails(){

        List<String[]> list = new ArrayList<>();

        String sql =
                "SELECT e.exam_id, s.subject_code, s.subject_name, s.semester, e.exam_date, e.session " +
                "FROM exams e JOIN subjects s ON e.subject_id = s.subject_id";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

            while(rs.next()){

                list.add(new String[]{
                        rs.getString("exam_id"),
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getString("semester"),
                        rs.getString("exam_date"),
                        rs.getString("session")
                });
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }

    public void deleteExam(int examId){

        String sql = "DELETE FROM exams WHERE exam_id=?";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setInt(1,examId);
            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}