package com.example.ai_resume_analyzer;

import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JobListingRepository jobListingRepository;

    public AuthController(UserRepository userRepository,JobListingRepository jobListingRepository) {
        this.userRepository = userRepository;
        this.jobListingRepository = jobListingRepository;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String fullName,
                               @RequestParam String email,
                               @RequestParam String password,
                               Model model) {
        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error", "An account with this email already exists.");
            return "register";
        }
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        return "redirect:/login?registered=true";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {
        User user = userRepository.findByEmail(email).orElse(null);
if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
    model.addAttribute("error", "Invalid email or password");
    return "login";
}
session.setAttribute("userId", user.getId());
return "redirect:/dashboard";
                            }



@GetMapping("/dashboard")
public String dashboard(HttpSession session, Model model) {
    Long userId = (Long) session.getAttribute("userId");
    if (userId == null) {
        return "redirect:/login";
    }
    User user = userRepository.findById(userId).orElse(null);
    if (user == null) {
        return "redirect:/login";
    }
    model.addAttribute("user", user);
    model.addAttribute("jobCount", jobListingRepository.count());
    return "dashboard";
}
    

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
