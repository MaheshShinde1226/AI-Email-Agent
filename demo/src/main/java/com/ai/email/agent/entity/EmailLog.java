package com.ai.email.agent.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class EmailLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String emailBody;

    private String intent;

    @Column(columnDefinition = "TEXT")
    private String aiReply;

    @Column
    private Double confidenceScore;

    @Column
    private String language;

    @Column
    private String status; // SENT / ESCALATED

    private LocalDateTime createdAt = LocalDateTime.now();
}
