package com.example.ai_resume_analyzer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class AiFeedbackService {

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String generateFeedback(String targetRole, String resumeText, String jobDescription,
                                   int score, String matchedSkills, String missingSkills) {
        if (apiKey == null || apiKey.isBlank()) {
            return buildFallbackFeedback(targetRole, score, matchedSkills, missingSkills);
        }

        try {
            String prompt = "You are a concise technical recruiter. Target role: " + targetRole
                + ". Match score: " + score + "%. Matched skills: " + matchedSkills
                + ". Missing skills: " + missingSkills
                + ". Give 3 short, actionable bullet points to improve this resume for the role. "
                + "Keep it under 120 words. Resume excerpt: " + trim(resumeText, 1200)
                + " JD excerpt: " + trim(jobDescription, 800);

            String escaped = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");

            String body = """
                {"contents":[{"parts":[{"text":"%s"}]}]}
                """.formatted(escaped);

            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String extracted = extractTextFromJson(response.body());
                if (!extracted.isBlank()) {
                    return extracted;
                }
            }
        } catch (Exception ignored) {
            // Fall through to deterministic feedback so the demo never breaks offline
        }

        return buildFallbackFeedback(targetRole, score, matchedSkills, missingSkills);
    }

    private String buildFallbackFeedback(String role, int score, String matched, String missing) {
        return "AI Suggestions (offline fallback) for " + role + " (" + score + "% match):\n"
            + "• Highlight projects demonstrating your matched skills: " + matched + ".\n"
            + "• Add measurable results (e.g., % faster load time, users served) to your top project.\n"
            + "• Address missing skills (" + missing + ") via a mini-project or coursework section.";
    }

    private String trim(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max);
    }

    private String extractTextFromJson(String json) {
        String marker = "\"text\": \"";
        int start = json.indexOf(marker);
        if (start == -1) return "";
        start += marker.length();
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c == 'n') sb.append('\n');
                else if (c == '"') sb.append('"');
                else if (c == '\\') sb.append('\\');
                else sb.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }
}