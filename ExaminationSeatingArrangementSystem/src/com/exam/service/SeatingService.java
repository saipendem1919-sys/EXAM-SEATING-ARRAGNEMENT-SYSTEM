package com.exam.service;

import com.exam.exception.CapacityExceededException;
import com.exam.exception.InvalidDataException;
import com.exam.model.SeatingAllocation;
import com.exam.util.DBConnection;
import com.exam.util.ValidationUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SeatingService {

    public List<SeatingAllocation> generateSeatingByDate(String examDateText)
            throws InvalidDataException, CapacityExceededException {

        LocalDate examDate = ValidationUtil.validateDate(examDateText);

        try (Connection con = DBConnection.getConnection()) {

            List<ExamInfo> exams = fetchExamsByDate(con, examDate);
            if (exams.isEmpty()) {
                throw new InvalidDataException("No exams found for selected date: " + examDate);
            }

            List<HallInfo> halls = fetchHalls(con);
            if (halls.isEmpty()) {
                throw new InvalidDataException("No exam halls available. Please add halls first.");
            }

            int totalCapacity = 0;
            for (HallInfo hall : halls) {
                if (hall.capacity <= 0) {
                    throw new InvalidDataException("Invalid hall capacity found for hall " + hall.hallNo + ".");
                }
                totalCapacity += hall.capacity;
            }

            LinkedHashMap<Integer, Deque<String>> examStudentQueues = new LinkedHashMap<>();

            for (ExamInfo exam : exams) {
                List<String> rollNumbers = fetchStudentRollNumbersForSubject(con, exam.subjectId);

                if (rollNumbers.isEmpty()) {
                    throw new InvalidDataException(
                            "No students found for exam ID " + exam.examId + " on " + examDate + "."
                    );
                }

                examStudentQueues.put(exam.examId, new ArrayDeque<>(rollNumbers));
            }

            int totalStudents = 0;
            for (Deque<String> queue : examStudentQueues.values()) {
                totalStudents += queue.size();
            }

            if (totalStudents > totalCapacity) {
                throw new CapacityExceededException(
                        "Total hall capacity exceeded. Students: " + totalStudents +
                        ", Available seats: " + totalCapacity
                );
            }

            deleteOldSeatingForDate(con, examDate);

            SeatAllocator allocator = new SeatAllocator(halls);
            List<SeatingAllocation> allocations = new ArrayList<>();

            // Round robin while more than one exam queue has students
            while (countNonEmptyQueues(examStudentQueues) > 1) {
                for (Map.Entry<Integer, Deque<String>> entry : examStudentQueues.entrySet()) {
                    int examId = entry.getKey();
                    Deque<String> queue = entry.getValue();

                    if (!queue.isEmpty()) {
                        String rollNo = queue.pollFirst();
                        SeatingAllocation allocation = allocator.allocateNormal(rollNo, examId);
                        allocations.add(allocation);
                    }
                }
            }

            // Leftover students of one exam only -> leave one seat gap
            int remainingExamId = -1;
            Deque<String> remainingQueue = null;

            for (Map.Entry<Integer, Deque<String>> entry : examStudentQueues.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    remainingExamId = entry.getKey();
                    remainingQueue = entry.getValue();
                    break;
                }
            }

            if (remainingQueue != null) {

    // Leave one empty seat BEFORE starting leftover students
    allocator.skipOneSeatBeforeLeftover();

    while (!remainingQueue.isEmpty()) {
        String rollNo = remainingQueue.pollFirst();
        boolean leaveGapAfter = !remainingQueue.isEmpty();

        SeatingAllocation allocation =
                allocator.allocateWithOptionalGap(rollNo, remainingExamId, leaveGapAfter);

        allocations.add(allocation);
    }
}

            insertAllocations(con, allocations);

            return allocations;

        } catch (InvalidDataException | CapacityExceededException e) {
            throw e;
        } catch (SQLException e) {
            throw new InvalidDataException("Database error during seating generation: " + e.getMessage());
        }
    }

    public List<SeatingAllocation> getSeatingReport() throws InvalidDataException {
        List<SeatingAllocation> list = new ArrayList<>();

        String sql =
                "SELECT student_rollno, exam_id, hall_no, seat_no " +
                "FROM seating_generation " +
                "ORDER BY hall_no, CAST(seat_no AS UNSIGNED)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                SeatingAllocation allocation = new SeatingAllocation();
                allocation.setStudentRollNo(rs.getString("student_rollno"));
                allocation.setExamId(rs.getInt("exam_id"));
                allocation.setHallNo(rs.getString("hall_no"));
                allocation.setSeatNo(rs.getString("seat_no"));
                list.add(allocation);
            }

        } catch (SQLException e) {
            throw new InvalidDataException("Unable to load seating report: " + e.getMessage());
        }

        return list;
    }

    private List<ExamInfo> fetchExamsByDate(Connection con, LocalDate examDate) throws SQLException {
        List<ExamInfo> list = new ArrayList<>();

        String sql =
                "SELECT exam_id, subject_id " +
                "FROM exams " +
                "WHERE exam_date = ? " +
                "ORDER BY exam_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(examDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ExamInfo info = new ExamInfo();
                    info.examId = rs.getInt("exam_id");
                    info.subjectId = rs.getInt("subject_id");
                    list.add(info);
                }
            }
        }

        return list;
    }

    private List<String> fetchStudentRollNumbersForSubject(Connection con, int subjectId) throws SQLException {
        List<String> rollNumbers = new ArrayList<>();

        String sql =
                "SELECT roll_number " +
                "FROM students " +
                "WHERE subject_id = ? " +
                "ORDER BY roll_number";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rollNumbers.add(rs.getString("roll_number"));
                }
            }
        }

        return rollNumbers;
    }

    private List<HallInfo> fetchHalls(Connection con) throws SQLException {
        List<HallInfo> list = new ArrayList<>();

        String sql =
                "SELECT hall_number, capacity " +
                "FROM exam_halls " +
                "ORDER BY hall_number";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                HallInfo hall = new HallInfo();
                hall.hallNo = rs.getString("hall_number");
                hall.capacity = rs.getInt("capacity");
                list.add(hall);
            }
        }

        return list;
    }

    private void deleteOldSeatingForDate(Connection con, LocalDate examDate) throws SQLException {
        String sql =
                "DELETE FROM seating_generation " +
                "WHERE exam_id IN (SELECT exam_id FROM exams WHERE exam_date = ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(examDate));
            ps.executeUpdate();
        }
    }

    private void insertAllocations(Connection con, List<SeatingAllocation> allocations) throws SQLException {
        String sql =
                "INSERT INTO seating_generation (student_rollno, exam_id, hall_no, seat_no) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (SeatingAllocation allocation : allocations) {
                ps.setString(1, allocation.getStudentRollNo());
                ps.setInt(2, allocation.getExamId());
                ps.setString(3, allocation.getHallNo());
                ps.setString(4, allocation.getSeatNo());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private int countNonEmptyQueues(LinkedHashMap<Integer, Deque<String>> map) {
        int count = 0;
        for (Deque<String> queue : map.values()) {
            if (!queue.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private static class ExamInfo {
        int examId;
        int subjectId;
    }

    private static class HallInfo {
        String hallNo;
        int capacity;
    }

    private static class SeatAllocator {

        private final List<HallInfo> halls;
        private int hallIndex = 0;
        private int currentSeat = 1;

        SeatAllocator(List<HallInfo> halls) {
            this.halls = halls;
        }
        void skipOneSeatBeforeLeftover() throws CapacityExceededException {
    moveToNextAvailableSeat();

    if (hallIndex >= halls.size()) {
        throw new CapacityExceededException(
                "Not enough seats to leave an empty gap before leftover students."
        );
    }

    advanceOnePosition(); // skip one seat before first leftover student
}

        SeatingAllocation allocateNormal(String rollNo, int examId) throws CapacityExceededException {
            moveToNextAvailableSeat();

            if (hallIndex >= halls.size()) {
                throw new CapacityExceededException("No more seats available while generating seating.");
            }

            HallInfo hall = halls.get(hallIndex);

            SeatingAllocation allocation =
                    new SeatingAllocation(rollNo, examId, hall.hallNo, String.valueOf(currentSeat));

            advanceOnePosition();

            return allocation;
        }

        SeatingAllocation allocateWithOptionalGap(String rollNo, int examId, boolean leaveGapAfter)
                throws CapacityExceededException {

            moveToNextAvailableSeat();

            if (hallIndex >= halls.size()) {
                throw new CapacityExceededException("No more seats available while generating seating.");
            }

            HallInfo hall = halls.get(hallIndex);

            SeatingAllocation allocation =
                    new SeatingAllocation(rollNo, examId, hall.hallNo, String.valueOf(currentSeat));

            advanceOnePosition();

            if (leaveGapAfter) {
                if (!hasPositionAvailable()) {
                    throw new CapacityExceededException(
                            "Not enough seats to maintain alternate-seat spacing for leftover students."
                    );
                }
                advanceOnePosition(); // intentionally leave one seat empty
            }

            return allocation;
        }

        private void moveToNextAvailableSeat() {
            while (hallIndex < halls.size() && currentSeat > halls.get(hallIndex).capacity) {
                hallIndex++;
                currentSeat = 1;
            }
        }

        private boolean hasPositionAvailable() {
            moveToNextAvailableSeat();
            return hallIndex < halls.size();
        }

        private void advanceOnePosition() {
            currentSeat++;
            moveToNextAvailableSeat();
        }
    }
}