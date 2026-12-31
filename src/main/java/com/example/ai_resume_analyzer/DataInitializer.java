package com.example.ai_resume_analyzer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final JobListingRepository jobRepository;

    public DataInitializer(JobListingRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) {
        if (jobRepository.count() == 0) {
            jobRepository.saveAll(List.of(
                new JobListing("Java Spring Boot Developer", "Infosys", "Pune", "Hinjewadi", "Hybrid", "4.5 - 7 LPA", "Java, Spring Boot, MySQL, REST API", "#"),
                new JobListing("Junior Full Stack Developer", "Persistent Systems", "Pune", "Hinjewadi", "Onsite", "4 - 6 LPA", "Java, React, SQL, Git", "#"),
                new JobListing("Software Engineer Intern", "Tata Technologies", "PCMC", "Pimpri", "Onsite", "3 - 4.5 LPA", "Java, Python, SQL, HTML, CSS", "#"),
                new JobListing("Backend Java Developer", "KPIT Technologies", "Pune", "Baner", "Hybrid", "5 - 8 LPA", "Java, Spring Boot, Hibernate, MySQL", "#"),
                new JobListing("Web Developer (Fresher)", "Tech Mahindra", "PCMC", "Chinchwad", "Hybrid", "3.5 - 5 LPA", "HTML, CSS, JavaScript, Java", "#"),
                new JobListing("Data Analyst", "Cognizant", "Pune", "Wakad", "Hybrid", "4 - 6.5 LPA", "SQL, Python, Excel, Power BI", "#"),
                new JobListing("Frontend React Developer", "PubMatic", "Pune", "Kharadi", "Hybrid", "5 - 9 LPA", "React, JavaScript, HTML, CSS", "#"),
                new JobListing("QA Automation Engineer", "Dassault Systemes", "PCMC", "Hinjewadi", "Hybrid", "4 - 7 LPA", "Java, Selenium, SQL, Testing", "#")
            ));
        }
    }
}