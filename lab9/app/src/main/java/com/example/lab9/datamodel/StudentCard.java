package com.example.lab9.datamodel;

import java.io.Serializable;
import java.util.Date;

public class StudentCard implements Serializable {

    private String cardNumber;
    private Date issuedOn;
    private float balance;

    public StudentCard(String cardNumber, Date issuedOn, float balance) {
        this.cardNumber = cardNumber;
        this.issuedOn = issuedOn;
        this.balance = balance;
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
