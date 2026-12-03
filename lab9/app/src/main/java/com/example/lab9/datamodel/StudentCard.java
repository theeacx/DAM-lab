package com.example.lab9.datamodel;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;
// 1 - to - 1
//1 student has one card, one card belongs to one student

@Entity(tableName = "student_cards", foreignKeys = @ForeignKey(entity = Student.class,
        parentColumns = "id",
        childColumns = "studentId",
        onDelete = ForeignKey.CASCADE))
public class StudentCard implements Serializable {
    @PrimaryKey
    private long studentId;
    private String cardNumber;
    private Date issuedOn;
    private float balance;

    public StudentCard() {
    }

    @Ignore
    public StudentCard(String cardNumber, Date issuedOn, float balance) {
        this.cardNumber = cardNumber;
        this.issuedOn = issuedOn;
        this.balance = balance;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public Date getIssuedOn() {
        return issuedOn;
    }

    public void setIssuedOn(Date issuedOn) {
        this.issuedOn = issuedOn;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }
}
