package com.quiz.model;

public class Admin extends User {
    public Admin(String name) {
        super(name, Role.ADMIN);
    }
}
