package com.example.ai_resume_analyzer; // update to your actual package

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByEmailOrderBySubmittedAtDesc(String email);
    List<JobApplication> findAllByOrderBySubmittedAtDesc();
}
