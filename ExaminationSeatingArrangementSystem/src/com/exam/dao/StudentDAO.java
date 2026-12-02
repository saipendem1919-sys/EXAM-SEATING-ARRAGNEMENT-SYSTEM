package com.exam.dao;

import com.exam.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public void addStudent(String roll,String name,String branch,int semester,int subjectId){

        String sql="INSERT INTO students(roll_number,name,branch,semester,subject_id) VALUES(?,?,?,?,?)";

        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){

            ps.setString(1,roll);
            ps.setString(2,name);
            ps.setString(3,branch);
            ps.setInt(4,semester);
            ps.setInt(5,subjectId);

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    public List<String[]> getStudents(){

        List<String[]> list=new ArrayList<>();

        String sql=
        "SELECT st.student_id,st.roll_number,st.name,st.branch,st.semester,s.subject_code " +
        "FROM students st JOIN subjects s ON st.subject_id=s.subject_id";

        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){

            while(rs.next()){

                list.add(new String[]{
                        rs.getString("student_id"),
                        rs.getString("roll_number"),
                        rs.getString("name"),
                        rs.getString("branch"),
                        rs.getString("semester"),
                        rs.getString("subject_code")
                });
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }

    public void deleteStudent(int id){

        String sql="DELETE FROM students WHERE student_id=?";

        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){

            ps.setInt(1,id);
            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}