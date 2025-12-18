package com.example.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ClaimStatusStep implements Serializable {

    private String label;
    private boolean completed;
    private Boolean approved;
    private LocalDateTime time;

    public ClaimStatusStep(String label, boolean completed,
                           Boolean approved, LocalDateTime time) {
        this.label = label;
        this.completed = completed;
        this.approved = approved;
        this.time = time;
    }

    public String getLabel() { return label; }
    public boolean isCompleted() { return completed; }
    public Boolean getApproved() { return approved; }
    public LocalDateTime getTime() { return time; }
}
