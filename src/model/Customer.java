package model;

import java.time.LocalDate;

/** A bank customer (inherits name and email from Person). */
public class Customer extends Person {
    private static final long serialVersionUID = 1L;
    private static int customerCounter = 0;

    private final String customerId;
    private final String phone;
    private final LocalDate joinedOn;

    public Customer(String name, String email, String phone) {
        super(name, email);
        this.customerId = "CUS" + String.format("%03d", ++customerCounter);
        this.phone = phone;
        this.joinedOn = LocalDate.now();
    }

    public static void syncCounter(int highest) {
        customerCounter = Math.max(customerCounter, highest);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getJoinedOn() {
        return joinedOn;
    }

    @Override
    public void displayDetails() {
        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Phone: " + phone);
    }
}
