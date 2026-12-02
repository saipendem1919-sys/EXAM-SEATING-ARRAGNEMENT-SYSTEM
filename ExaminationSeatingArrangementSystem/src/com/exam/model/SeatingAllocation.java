package com.exam.model;

public class SeatingAllocation {

    private String studentRollNo;
    private int examId;
    private String hallNo;
    private String seatNo;

    public SeatingAllocation() {
    }

    public SeatingAllocation(String studentRollNo, int examId, String hallNo, String seatNo) {
        this.studentRollNo = studentRollNo;
        this.examId = examId;
        this.hallNo = hallNo;
        this.seatNo = seatNo;
    }

    public String getStudentRollNo() {
        return studentRollNo;
    }

    public void setStudentRollNo(String studentRollNo) {
        this.studentRollNo = studentRollNo;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getHallNo() {
        return hallNo;
    }

    public void setHallNo(String hallNo) {
        this.hallNo = hallNo;
    }

    public String getSeatNo() {
        return seatNo;
    }

    public void setSeatNo(String seatNo) {
        this.seatNo = seatNo;
    }

    @Override
    public String toString() {
        return "SeatingAllocation{" +
                "studentRollNo='" + studentRollNo + '\'' +
                ", examId=" + examId +
                ", hallNo='" + hallNo + '\'' +
                ", seatNo='" + seatNo + '\'' +
                '}';
    }
}