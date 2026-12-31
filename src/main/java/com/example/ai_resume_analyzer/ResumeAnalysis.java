package com.example.ai_resume_analyzer;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resume_analyses")
public class ResumeAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String targetRole;

    @Column(columnDefinition = "TEXT")
    private String resumeText;

    @Column(columnDefinition = "TEXT")
    private String jobDescription;

    private int score;

    @Column(columnDefinition = "TEXT")
    private String matchedSkills;

    @Column(columnDefinition = "TEXT")
    private String missingSkills;

    @Column(columnDefinition = "TEXT")
    private String aiFeedback;

    private LocalDateTime createdAt;

    public ResumeAnalysis() {}

    public ResumeAnalysis(Long userId, String targetRole, String resumeText,
                          String jobDescription, int score, String matchedSkills,
                          String missingSkills, String aiFeedback) {
        this.userId = userId;
        this.targetRole = targetRole;
        this.resumeText = resumeText;
        this.jobDescription = jobDescription;
        this.score = score;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.aiFeedback = aiFeedback;
        this.createdAt = LocalDateTime.now();
    };
    

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getTargetRole() { return targetRole; }
    public String getResumeText() { return resumeText; }
    public String getJobDescription() { return jobDescription; }
    public int getScore() { return score; }
    public String getMatchedSkills() { return matchedSkills; }
    public String getMissingSkills() { return missingSkills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getAiFeedback() { return aiFeedback; }
}