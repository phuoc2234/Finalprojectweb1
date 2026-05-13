package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "subjects")
public class Subject {
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(columnDefinition = "UNIQUEIDENTIFIER", updatable = false, nullable = false)
    private UUID id;

    @NotBlank(message = "Ma mon hoc bat buoc")
    @Size(max = 50, message = "Ma mon hoc toi da 50 ky tu")
    @Column(length = 50, nullable = false)
    private String code;

    @NotBlank(message = "Ten mon hoc bat buoc")
    @Size(max = 150, message = "Ten mon hoc toi da 150 ky tu")
    @Column(length = 150, nullable = false)
    private String name;

    @NotNull(message = "So tin chi bat buoc")
    @Column(name = "credit", nullable = false)
    private Integer credit;

    @Column(name = "is_active")
    private Boolean isActive;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getCredit() { return credit; }
    public void setCredit(Integer credit) { this.credit = credit; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
