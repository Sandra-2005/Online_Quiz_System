package com.quiz.model;
public abstract class User {
    private final String name;
    private final Role role;

    protected User(String name, Role role) {
        // Fall back to the role name so the header is never blank.
        this.name = (name == null || name.trim().isEmpty()) ? role.getLabel() : name.trim();
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public boolean canBuildQuizzes() {
        return role.canBuildQuizzes();
    }

    public String getInitial() {
        return name.substring(0, 1).toUpperCase();
    }
}
