package com.example.ai_resume_analyzer;

import jakarta.persistence.*;

@Entity
@Table(name = "job_listings")
public class JobListing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String company;
    private String city;           // Pune or PCMC
    private String area;           // Hinjewadi, Wakad, Pimpri, Chinchwad, Baner, Kharadi
    private String workMode;       // Onsite, Hybrid, Remote
    private String salaryLpa;
    private String requiredSkills;
    private String applyUrl;

    public JobListing() {}

    public JobListing(String title, String company, String city, String area,
                      String workMode, String salaryLpa, String requiredSkills, String applyUrl) {
        this.title = title;
        this.company = company;
        this.city = city;
        this.area = area;
        this.workMode = workMode;
        this.salaryLpa = salaryLpa;
        this.requiredSkills = requiredSkills;
        this.applyUrl = applyUrl;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getCity() { return city; }
    public String getArea() { return area; }
    public String getWorkMode() { return workMode; }
    public String getSalaryLpa() { return salaryLpa; }
    public String getRequiredSkills() { return requiredSkills; }
    public String getApplyUrl() { return applyUrl; }
}

