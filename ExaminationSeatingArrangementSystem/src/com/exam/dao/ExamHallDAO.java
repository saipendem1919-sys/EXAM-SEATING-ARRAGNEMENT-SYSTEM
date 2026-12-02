package com.exam.dao;

import com.exam.model.ExamHall;
import com.exam.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamHallDAO {

    public void addHall(ExamHall hall) {

        String sql = "INSERT INTO exam_halls(hall_number,capacity) VALUES(?,?)";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hall.getHallNumber());
            ps.setInt(2, hall.getCapacity());

            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public List<ExamHall> getAllHalls() {

        List<ExamHall> halls = new ArrayList<>();

        String sql = "SELECT * FROM exam_halls";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while(rs.next()) {

                ExamHall hall = new ExamHall();

                hall.setHallId(rs.getInt("hall_id"));
                hall.setHallNumber(rs.getString("hall_number"));
                hall.setCapacity(rs.getInt("capacity"));

                halls.add(hall);
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return halls;
    }

    public void deleteHall(int hallId) {

        String sql = "DELETE FROM exam_halls WHERE hall_id=?";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, hallId);
            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void updateHall(ExamHall hall) {

        String sql = "UPDATE exam_halls SET hall_number=?, capacity=? WHERE hall_id=?";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hall.getHallNumber());
            ps.setInt(2, hall.getCapacity());
            ps.setInt(3, hall.getHallId());

            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}