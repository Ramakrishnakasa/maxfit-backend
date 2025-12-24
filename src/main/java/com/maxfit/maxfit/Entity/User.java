package com.maxfit.maxfit.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")  // correct table name mapping
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // follow camelCase convention

    @Column(nullable = false, unique = true) // email should be unique
    private String email;

    @Column(nullable = false)
    private String password;  // store hashed password, not raw password

    @Column(nullable = false)
    private String username;

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    @Column(nullable = false)
    private String roleId;
    // default constructor
    public User() {
    }

    // constructor with fields
    public User(Long id, String email, String passwordHash, String username) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.username = username;
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
