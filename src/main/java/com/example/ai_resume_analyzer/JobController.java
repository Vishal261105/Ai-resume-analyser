package com.example.ai_resume_analyzer;

import java.nio.file.StandardCopyOption;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.Loader;

@Controller
public class JobController {
    private final JobListingRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
public JobController(JobListingRepository jobRepository,
                     JobApplicationRepository jobApplicationRepository) {
    this.jobRepository = jobRepository;
    this.jobApplicationRepository = jobApplicationRepository;
}    

    @GetMapping("/jobs")
    public String listJobs(@RequestParam(required = false) String city,
                           @RequestParam(required = false) String area,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        model.addAttribute("jobs", jobRepository.searchJobs(city, area, keyword));
        model.addAttribute("city", city);
        model.addAttribute("area", area);
        model.addAttribute("keyword", keyword);
        return "jobs";
    }
    @PostMapping( "/jobs/apply")
public String applyForJob(
        @RequestParam (required = false)Long jobId,
        @RequestParam (required = false)String applicantName,
        @RequestParam (required = false)String email,
        @RequestParam (required = false)String phone,
        @RequestParam(required = false) String location,
        @RequestParam(required = false) String qualification,
        @RequestParam(required = false) String experience,
        @RequestParam(required = false) String expectedCtc,
        @RequestParam(required = false) String profileUrl,
        @RequestParam("resumeFile") MultipartFile resumeFile,
        @RequestParam(value = "supportingDocs", required = false) MultipartFile[] supportingDocs,
        @RequestParam(required = false) String coverNote,
        RedirectAttributes redirectAttributes) {
    try {
            Path uploadDir = Paths.get("uploads", "applications", String.valueOf(jobId == null ? "general" : jobId));
            Files.createDirectories(uploadDir);
    
String savedResumePath = null;
if (resumeFile != null && !resumeFile.isEmpty()) {
    String rawName = resumeFile.getOriginalFilename();
    String safeResumeName = (rawName == null || rawName.isBlank())
            ? "resume.pdf"
            : Path.of(rawName).getFileName().toString();
    Path targetResume = uploadDir.resolve(System.currentTimeMillis() + "_resume_" + safeResumeName);
  Files.copy(resumeFile.getInputStream(), targetResume, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    savedResumePath = targetResume.toString().replace("\\", "/");
} 

    java.util.List<String> docPaths = new java.util.ArrayList<>();
    if (supportingDocs != null) {
        for (MultipartFile doc : supportingDocs) {
            if (doc == null || doc.isEmpty()) continue;
            String rawDoc = doc.getOriginalFilename();
            String safeDocName = (rawDoc == null || rawDoc.isBlank())
                    ? "doc"
                    : Path.of(rawDoc).getFileName().toString();
            Path targetDoc = uploadDir.resolve(System.currentTimeMillis() + "_doc_" + safeDocName);
            Files.copy(doc.getInputStream(), targetDoc, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            docPaths.add(targetDoc.toString().replace("\\", "/"));
        }
    }

    JobApplication app = new JobApplication();
    app.setJobId(jobId == null ? null : String.valueOf(jobId));
    app.setApplicantName(applicantName);
    app.setEmail(email);
    app.setPhone(phone);
    app.setLocation(location);
    app.setQualification(qualification);
    app.setExperience(experience);
    app.setExpectedCtc(expectedCtc);
    app.setProfileUrl(profileUrl);
    app.setCoverNote(coverNote);
    app.setResumePath(savedResumePath);
    app.setSupportingDocsPaths(docPaths.isEmpty() ? null : String.join(",", docPaths));

    jobApplicationRepository.save(app);

    String displayName = (applicantName == null || applicantName.isBlank()) ? "Applicant" : applicantName;
    redirectAttributes.addFlashAttribute("applySuccess", "Application submitted for " + displayName + ".");
} catch (Exception e) {
    e.printStackTrace();
    redirectAttributes.addFlashAttribute("applyError", "Could not submit application.");
}
return "redirect:/jobs";}

@PostMapping("/jobs/match-resume")
public String matchJobsByResume(@RequestParam("resume") MultipartFile resume, Model model) {
    List<JobListing> allJobs = jobRepository.findAll();
   List<JobMatch> matchedJobs = new ArrayList<>();

    try {
        String resumeText = "";
        if (resume != null && !resume.isEmpty()) {
            try (PDDocument document = Loader.loadPDF(resume.getBytes())) {
                PDFTextStripper stripper = new PDFTextStripper();
                resumeText = stripper.getText(document).toLowerCase();
            }
        }

        for (JobListing job : allJobs) {
            if (job.getRequiredSkills() == null || job.getRequiredSkills().isBlank()) {
                continue;
            }
            String[] skills = job.getRequiredSkills().split(",");
            int matched = 0;
            for (String skill : skills) {
                String cleanSkill = skill.trim().toLowerCase();
                if (!cleanSkill.isEmpty() && resumeText.contains(cleanSkill)) {
                    matched++;
                }
            }
            if (matched > 0) {
                int score = (int) Math.round((matched * 100.0) / skills.length);
                Map<String, Object> entry = new HashMap<>();
                entry.put("job", job);
                entry.put("score", score);
                matchedJobs.add(new JobMatch(job, score));
            }
        }

        matchedJobs.sort((a, b) -> Integer.compare(b.getScore(), a.getScore())); 
        model.addAttribute("jobs", allJobs);
        model.addAttribute("matchedJobs", matchedJobs);
        model.addAttribute("matchMessage", matchedJobs.isEmpty()
                ? "No matching skills found in your resume. Showing all Pune & PCMC jobs."
                : "Found " + +matchedJobs.size() + " matching jobs in Pune & PCMC based on your resume!");
    } catch (Exception e) {
        model.addAttribute("jobs", allJobs);
        model.addAttribute("applyError", "Could not read the uploaded PDF resume. Please upload a valid PDF.");
    }
    return "jobs";

}
public static class JobMatch {
        private final JobListing job;
        private final int score;

        public JobMatch(JobListing job, int score) {
            this.job = job;
            this.score = score;
        }

        public JobListing getJob() { return job; }
        public int getScore() { return score; }
    }
}