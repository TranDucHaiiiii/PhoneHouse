package com.example.phonethehouse.Controller;

import com.example.phonethehouse.Model.Account;
import com.example.phonethehouse.Repository.AccountRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private AccountRepository accountRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        String normalizedUsername = username == null ? "" : username.trim();
        Account acc = accountRepo.findByUsername(normalizedUsername).orElse(null);
        if (acc == null || !verifyAndUpgradePassword(acc, password)) {
            model.addAttribute("error", "Sai tai khoan hoac mat khau");
            return "login";
        }

        session.setAttribute("user", acc);
        if ("ADMIN".equalsIgnoreCase(acc.getRole())) {
            return "redirect:/admin";
        }

        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("account", new Account());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("account") Account account,
                                  @RequestParam("confirmPassword") String confirmPassword,
                                  Model model) {

        if (accountRepo.existsById(account.getUsername())) {
            model.addAttribute("error", "Username da ton tai, hay chon ten khac.");
            return "register";
        }

        if (!account.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Mat khau nhap lai khong khop.");
            return "register";
        }

        account.setRole("USER");
        // Always hash password before writing to DB.
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        accountRepo.save(account);
        return "redirect:/login?registered=true";
    }

    private boolean verifyAndUpgradePassword(Account acc, String rawPassword) {
        if (rawPassword == null || acc.getPassword() == null) {
            return false;
        }

        // Primary path: bcrypt/encoded password.
        if (passwordEncoder.matches(rawPassword, acc.getPassword())) {
            return true;
        }

        // Backward compatibility for legacy plain-text passwords from old seed data.
        if (rawPassword.equals(acc.getPassword())) {
            acc.setPassword(passwordEncoder.encode(rawPassword));
            accountRepo.save(acc);
            return true;
        }

        return false;
    }
}
