package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(columnDefinition = "UNIQUEIDENTIFIER", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Ten sinh vien bat buoc")
    @Size(max = 100, message = "Ten sinh vien toi da 100 ky tu")
    @Column(length = 100, nullable = false)
    private String name;

    @NotBlank(message = "Email bat buoc")
    @Email(message = "Email khong dung dinh dang")
    @Size(max = 100, message = "Email toi da 100 ky tu")
    @Column(length = 100, nullable = false)
    private String email;

    @NotBlank(message = "Lop hoc bat buoc")
    @Size(max = 50, message = "Ten lop toi da 50 ky tu")
    @Column(name = "class_name", length = 50, nullable = false)
    private String className;

    public Student() {}

    public Student(String name, String email, String className) {
        this.name = name;
        this.email = email;
        this.className = className;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
