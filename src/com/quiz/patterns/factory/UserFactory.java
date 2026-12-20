package com.quiz.patterns.factory;

import com.quiz.model.Admin;
import com.quiz.model.Role;
import com.quiz.model.Student;
import com.quiz.model.Teacher;
import com.quiz.model.User;

/**
 * Creates the right {@link com.quiz.model.User} subclass for a role.
 * <p>
 * The role picker screen knows which role the student chose but must not know
 * that {@code Admin}, {@code Teacher} and {@code Student} exist; it asks this
 * class instead. That is the second Factory the brief asks for, the one for
 * user roles.
 */
public final class UserFactory {
    private UserFactory() {
    }

    public static User createUser(Role role, String name) {
        if (role == null) {
            throw new IllegalArgumentException("A user needs a role.");
        }
        // The only place in the program that names the three user classes.
        switch (role) {
            case ADMIN:
                return new Admin(name);
            case TEACHER:
                return new Teacher(name);
            case STUDENT:
            default:
                return new Student(name);
        }
    }
}
