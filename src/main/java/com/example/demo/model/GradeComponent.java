package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "grade_components")
public class GradeComponent {
    @Id
    @Column(name = "id", columnDefinition = "uniqueidentifier")
    private UUID id;

    @NotBlank(message = "Ma thanh phan bat buoc")
    @Size(max = 50, message = "Ma thanh phan toi da 50 ky tu")
    @Column(name = "component_code")
    private String componentCode;

    @NotBlank(message = "Ten thanh phan bat buoc")
    @Size(max = 100, message = "Ten thanh phan toi da 100 ky tu")
    @Column(name = "component_name")
    private String componentName;

    @NotNull(message = "Trong so bat buoc")
    @DecimalMin(value = "0.0", message = "Trong so phai tu 0 den 100")
    @DecimalMax(value = "100.0", message = "Trong so phai tu 0 den 100")
    @Column(name = "weight_percentage")
    private BigDecimal weightPercentage;

    @Column(name = "is_active")
    private Boolean isActive;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getComponentCode() { return componentCode; }
    public void setComponentCode(String componentCode) { this.componentCode = componentCode; }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public BigDecimal getWeightPercentage() { return weightPercentage; }
    public void setWeightPercentage(BigDecimal weightPercentage) { this.weightPercentage = weightPercentage; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
