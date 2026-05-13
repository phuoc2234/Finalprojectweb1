package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class BatchGradeComponentRequest {
    private UUID componentId;
    private BigDecimal score;

    public UUID getComponentId() { return componentId; }
    public void setComponentId(UUID componentId) { this.componentId = componentId; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}
