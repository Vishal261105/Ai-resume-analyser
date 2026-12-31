package com.example.ai_resume_analyzer;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Controller
public class AnalysisController {
    private final ResumeAnalysisRepository analysisRepository;
    private final AiFeedbackService aiFeedbackService;
    private final ResumePdfParserService resumePdfParserService;

    public AnalysisController(ResumeAnalysisRepository analysisRepository,
                              AiFeedbackService aiFeedbackService,ResumePdfParserService resumePdfParserService) {
        this.analysisRepository = analysisRepository;
        this.aiFeedbackService = aiFeedbackService;
        this.resumePdfParserService = resumePdfParserService;
    }
    private static final List<String> COMMON_SKILLS = List.of(
        "java", "spring boot", "mysql", "sql", "rest api", "hibernate",
        "html", "css", "javascript", "react", "python", "git",
        "docker", "aws", "selenium", "testing", "excel", "power bi"
    );


    @GetMapping("/analyze")
    public String showAnalyzePage() {
        return "analyze";
    }

    @PostMapping("/analyze")
    public String runAnalysis(@RequestParam String targetRole,
                              @RequestParam String resumeText,
                              @RequestParam String jobDescription,
                              HttpSession session,
                              Model model) {
        Long userId = (Long) session.getAttribute("userId");
        String resumeLower = resumeText.toLowerCase();
        String jdLower = jobDescription.toLowerCase();

        List<String> requiredInJd = new ArrayList<>();
        for (String skill : COMMON_SKILLS) {
            if (jdLower.contains(skill)) {
                requiredInJd.add(skill);
            }
        }
        // Fallback if JD doesn't mention standard keywords
        if (requiredInJd.isEmpty()) {
            requiredInJd.addAll(List.of("java", "spring boot", "mysql", "html", "css", "javascript", "git"));
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : requiredInJd) {
            if (resumeLower.contains(skill)) {
                matched.add(skill);
            } else {
                missing.add(skill);
            }
        }

        int score = Math.round((matched.size() * 100.0f) / requiredInJd.size());
        String matchedStr = matched.isEmpty() ? "None" : String.join(", ", matched);
        String missingStr = missing.isEmpty() ? "None" : String.join(", ", missing);

        String aiFeedback = aiFeedbackService.generateFeedback(
            targetRole, resumeText, jobDescription, score, matchedStr, missingStr
        );

        ResumeAnalysis analysis = new ResumeAnalysis(
            userId, targetRole, resumeText, jobDescription, score, matchedStr, missingStr, aiFeedback
        );

        analysisRepository.save(analysis);

        model.addAttribute("analysis", analysis);
        return "analyze";
    }
        @PostMapping("/analyze/upload-and-analyze")
public String uploadAndAnalyzePdf(@RequestParam("file") MultipartFile file,
                                  @RequestParam String targetRole,
                                  @RequestParam String jobDescription,
                                  HttpSession session,
                                  Model model) {
    Long userId = (Long) session.getAttribute("userId");
    if (userId == null) {
        return "redirect:/login";
    }
    if (file.isEmpty()) {
        model.addAttribute("error", "Please choose a PDF file first.");
        return "analyze";
    }
    try {
    String resumeText = resumePdfParserService.extractText(file);
    if (resumeText.isBlank()) {
        model.addAttribute("error", "No readable text found in this PDF. Try a text-based PDF or paste your resume text.");
        return "analyze";
    }
    model.addAttribute("uploadedFileName", file.getOriginalFilename());
    return runAnalysis(targetRole, resumeText, jobDescription, session, model);
} catch (IllegalArgumentException e) {
    model.addAttribute("error", e.getMessage());
    return "analyze";
} catch (Exception e) {
    e.printStackTrace();
    model.addAttribute("error", "Failed to read PDF: " + e.getMessage());
    return "analyze";
}
}

    @PostMapping("/resume/pdf")
public ResponseEntity<byte[]> downloadBuiltResume(
        @RequestParam String fullName,
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String phone,
        @RequestParam(required = false) String summary,
        @RequestParam(required = false) String skills,
        @RequestParam(required = false) String experience,
        @RequestParam(required = false) String education,
        @RequestParam(required = false) String projects,
    
            HttpSession session) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
}
        

    @GetMapping("/history")
    public String showHistory(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        List<ResumeAnalysis> analyses = (userId != null)
            ? analysisRepository.findByUserIdOrderByCreatedAtDesc(userId)
            : analysisRepository.findAll();
        model.addAttribute("analyses", analyses);
        return "history";
    }
}



