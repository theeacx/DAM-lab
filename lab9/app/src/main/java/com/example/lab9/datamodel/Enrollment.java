package com.example.lab9.datamodel;

import java.io.Serializable;
import java.util.Date;

public class Enrollment implements Serializable {

    private Course course;
    private int grade;
    private Date examDate;

    public Enrollment(Course course, int grade, Date examDate) {
        this.course = course;
        this.grade = grade;
        this.examDate = examDate;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    public Date getExamDate() {
        return examDate;
    }

    public void setExamDate(Date examDate) {
        this.examDate = examDate;
    }
}
