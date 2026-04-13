package com.jobtracker.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InterviewRound round;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private InterviewMode mode = InterviewMode.VIDEO_CALL;

    @Column(length = 500)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private InterviewResult result = InterviewResult.PENDING;

    @Column(length = 1000)
    private String feedback;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id", nullable = false)
    private JobApplication jobApplication;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum InterviewRound {
        SCREENING,
        TECHNICAL_1,
        TECHNICAL_2,
        SYSTEM_DESIGN,
        HR,
        MANAGERIAL,
        FINAL
    }

    public enum InterviewMode {
        IN_PERSON,
        VIDEO_CALL,
        PHONE_CALL,
        TAKE_HOME_ASSIGNMENT
    }

    public enum InterviewResult {
        PENDING,
        PASSED,
        FAILED,
        NO_SHOW,
        RESCHEDULED
    }
}
