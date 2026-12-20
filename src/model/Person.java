package model;

import java.io.Serializable;

/** Abstract parent class for every person in the system. */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;

    public Person(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public abstract void displayDetails();
}
