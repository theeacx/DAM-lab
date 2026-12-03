package com.example.lab9.datamodel;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
//1 study group has many students (1 to many)
@Entity(tableName = "students", foreignKeys = @ForeignKey(entity = StudyGroup.class,
        parentColumns = "id",
        childColumns = "groupId", onDelete = ForeignKey.CASCADE),
        indices = @Index("groupId"))
public class Student implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String email;
    private Date birthDate;
    private float scholarship;
    private boolean budget;

    @Ignore
    private StudyGroup group;

    @Ignore
    private StudentCard card;

    @Ignore
    private ArrayList<Enrollment> grades = new ArrayList<>();

    private long groupId;

    public Student() {

    }
    @Ignore
    public Student(String name, String email, Date birthDate, float scholarship, boolean budget, StudyGroup group, StudentCard card) {
        this.name = name;
        this.email = email;
        this.birthDate = birthDate;
        this.scholarship = scholarship;
        this.budget = budget;
        this.group = group;
        this.groupId = group.getId();
        this.card = card;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getGroupId() {
        return groupId;
    }

    public void setGroupId(long groupId) {
        this.groupId = groupId;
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
