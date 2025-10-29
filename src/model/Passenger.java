package model;

import java.io.Serializable;

public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    private int passengerId;
    private String name;
    private int age;
    private String email;
    private String phone;
    private double balance;

    public Passenger() {
    }

    public Passenger(int passengerId, String name, int age, String email, String phone, double balance) {
        this.passengerId = passengerId;
        this.name = name;
        this.age = age;
        this.email = email;
        this.phone = phone;
        this.balance = balance;
    }

    // Getters and Setters
    public int getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(int passengerId) {
        this.passengerId = passengerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return String.format("Passenger [ID: %d, Name: %s, Age: %d, Email: %s, Balance: $%.2f]",
                passengerId, name, age, email, balance);
    }
}
