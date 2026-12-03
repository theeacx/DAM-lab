package com.example.lab9.datamodel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;

public class Student implements Serializable {

    private String name;
    private String email;
    private Date birthDate;
    private float scholarship;
    private boolean budget;
    private StudyGroup group;
    private StudentCard card;
    private ArrayList<Enrollment> grades = new ArrayList<>();

    public Student(String name, String email, Date birthDate, float scholarship, boolean budget, StudyGroup group, StudentCard card) {
        this.name = name;
        this.email = email;
        this.birthDate = birthDate;
        this.scholarship = scholarship;
        this.budget = budget;
        this.group = group;
        this.card = card;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public float getScholarship() {
        return scholarship;
    }

    public void setScholarship(float scholarship) {
        this.scholarship = scholarship;
    }

    public boolean isBudget() {
        return budget;
    }

    public void setBudget(boolean budget) {
        this.budget = budget;
    }

    public StudyGroup getGroup() {
        return group;
    }

    public void setGroup(StudyGroup group) {
        this.group = group;
    }

    public StudentCard getCard() {
        return card;
    }

    public void setCard(StudentCard card) {
        this.card = card;
    }

    public ArrayList<Enrollment> getGrades() {
        return grades;
    }

    public Double getAverage() {
        if (grades.isEmpty()) {
            return null;
        }
        double sum = 0;
        for (Enrollment enrollment : grades) {
            sum += enrollment.getGrade();
        }
        return sum / grades.size();
    }

    public boolean hasGrade(Course course) {
        for (Enrollment enrollment : grades) {
            if (enrollment.getCourse().equals(course)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Student other = (Student) o;
        return Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return name;
    }
}
