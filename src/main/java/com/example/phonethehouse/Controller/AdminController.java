package com.example.phonethehouse.Controller;

import com.example.phonethehouse.Model.Account;
import com.example.phonethehouse.Model.Brand;
import com.example.phonethehouse.Model.Orders;
import com.example.phonethehouse.Model.Phone;
import com.example.phonethehouse.Repository.AccountRepository;
import com.example.phonethehouse.Repository.BrandRepository;
import com.example.phonethehouse.Repository.OrdersRepository;
import com.example.phonethehouse.Repository.PhoneRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    PhoneRepository phoneRepo;

    @Autowired
    OrdersRepository ordersRepo;

    @Autowired
    AccountRepository accountRepo;

    @Autowired
    BrandRepository brandRepo;

    @Autowired
    PasswordEncoder passwordEncoder;

    private boolean isAdmin(HttpSession session) {
        Account user = (Account) session.getAttribute("user");
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    private String requireAdmin(HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        return null;
    }

    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("totalPhones", phoneRepo.count());
        model.addAttribute("totalOrders", ordersRepo.count());
        model.addAttribute("totalUsers", accountRepo.count());
        return "admin-dashboard";
    }

    @GetMapping("/phones")
    public String phones(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("phone", new Phone());
        model.addAttribute("phones", phoneRepo.findAll());
        model.addAttribute("brands", brandRepo.findAll());
        return "admin-phones";
    }

    @GetMapping("/phones/edit/{id}")
    public String editPhone(HttpSession session, @PathVariable Integer id, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Phone phone = phoneRepo.findById(id).orElse(new Phone());
        model.addAttribute("phone", phone);
        model.addAttribute("phones", phoneRepo.findAll());
        model.addAttribute("brands", brandRepo.findAll());
        return "admin-phones";
    }

    @PostMapping("/phones/save")
    public String savePhone(HttpSession session, @ModelAttribute("phone") Phone phone) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        if (phone.getBrand() != null && phone.getBrand().getId() != null) {
            Brand brand = brandRepo.findById(phone.getBrand().getId()).orElse(null);
            phone.setBrand(brand);
        }

        phoneRepo.save(phone);
        return "redirect:/admin/phones";
    }

    @PostMapping("/phones/delete/{id}")
    public String deletePhone(@PathVariable("id") Integer id, HttpSession session) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        phoneRepo.deleteById(id);
        return "redirect:/admin/phones";
    }

    @GetMapping("/orders")
    public String orders(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("orders", ordersRepo.findAll());
        return "admin-orders";
    }

    @PostMapping("/orders/status")
    public String updateOrderStatus(@RequestParam("id") Integer id,
                                    @RequestParam("status") String status,
                                    HttpSession session) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Orders order = ordersRepo.findById(id).orElse(null);
        if (order != null) {
            order.setStatus(status);
            ordersRepo.save(order);
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/users")
    public String usersPage(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("users", accountRepo.findAll());
        model.addAttribute("activePage", "users");
        return "admin-users";
    }

    @GetMapping("/users/add")
    public String addUserPage(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("user", new Account());
        model.addAttribute("mode", "add");
        return "admin-users-add";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute("user") Account user,
                           HttpSession session,
                           Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        if (!accountRepo.existsById(user.getUsername())) {
            if (user.getPassword() == null || user.getPassword().isBlank()) {
                model.addAttribute("error", "Password is required for new user.");
                model.addAttribute("mode", "add");
                return "admin-users-add";
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            accountRepo.save(user);
            return "redirect:/admin/users";
        }

        Account existing = accountRepo.findById(user.getUsername()).orElse(null);
        if (existing == null) {
            return "redirect:/admin/users";
        }

        existing.setFullname(user.getFullname());
        existing.setEmail(user.getEmail());
        existing.setPhone(user.getPhone());
        existing.setRole(user.getRole());
        // Keep old password when admin leaves input blank.
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        accountRepo.save(existing);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{username}")
    public String editUser(@PathVariable("username") String username,
                           HttpSession session,
                           Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Account user = accountRepo.findById(username).orElse(null);
        if (user == null) {
            return "redirect:/admin/users";
        }

        user.setPassword("");
        model.addAttribute("user", user);
        model.addAttribute("mode", "edit");
        return "admin-users-add";
    }

    @PostMapping("/users/delete/{username}")
    public String deleteUser(@PathVariable("username") String username,
                             HttpSession session) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Account current = (Account) session.getAttribute("user");
        if (current != null && current.getUsername().equals(username)) {
            return "redirect:/admin/users";
        }

        accountRepo.deleteById(username);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/reset/{username}")
    public String resetPassword(@PathVariable("username") String username,
                                HttpSession session) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Account user = accountRepo.findById(username).orElse(null);
        if (user != null) {
            user.setPassword(passwordEncoder.encode("123456"));
            accountRepo.save(user);
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/export/csv")
    public void exportUsersToCSV(HttpServletResponse response,
                                 HttpSession session) throws IOException {
        if (!isAdmin(session)) {
            response.sendRedirect("/login");
            return;
        }

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=users.csv");

        List<Account> users = accountRepo.findAll();
        PrintWriter writer = response.getWriter();
        writer.println("Username,Fullname,Email,Phone,Role");

        for (Account u : users) {
            writer.println(
                    u.getUsername() + "," +
                            u.getFullname() + "," +
                            u.getEmail() + "," +
                            u.getPhone() + "," +
                            u.getRole()
            );
        }

        writer.flush();
        writer.close();
    }

    @GetMapping("/users/export/pdf")
    public void exportUsersToPDF(HttpServletResponse response,
                                 HttpSession session) throws Exception {
        if (!isAdmin(session)) {
            response.sendRedirect("/login");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=users.pdf");

        List<Account> users = accountRepo.findAll();
        com.lowagie.text.Document pdf = new com.lowagie.text.Document();
        com.lowagie.text.pdf.PdfWriter.getInstance(pdf, response.getOutputStream());

        pdf.open();
        pdf.add(new com.lowagie.text.Paragraph("DANH SACH TAI KHOAN"));
        pdf.add(new com.lowagie.text.Paragraph(" "));

        com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(5);
        table.addCell("Username");
        table.addCell("Fullname");
        table.addCell("Email");
        table.addCell("Phone");
        table.addCell("Role");

        for (Account u : users) {
            table.addCell(u.getUsername());
            table.addCell(u.getFullname());
            table.addCell(u.getEmail());
            table.addCell(u.getPhone());
            table.addCell(u.getRole());
        }

        pdf.add(table);
        pdf.close();
    }

    private double calculateOrderTotal(Orders order) {
        if (order.getOrderDetails() == null) {
            return 0.0;
        }

        return order.getOrderDetails().stream()
                .mapToDouble(d -> {
                    double price = d.getPrice() != null ? d.getPrice() : 0.0;
                    int qty = d.getQuantity() != null ? d.getQuantity() : 0;
                    return price * qty;
                })
                .sum();
    }

    @GetMapping("/revenue")
    public String revenuePage(HttpSession session, Model model) {
        String redirect = requireAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        List<Orders> allOrders = ordersRepo.findAll();

        List<Orders> completed = allOrders.stream()
                .filter(o -> o.getStatus() != null)
                .filter(o -> o.getStatus().equalsIgnoreCase("COMPLETED")
                        || o.getStatus().equalsIgnoreCase("SUCCESS")
                        || o.getStatus().equalsIgnoreCase("DA GIAO"))
                .toList();

        double totalRevenue = completed.stream()
                .mapToDouble(this::calculateOrderTotal)
                .sum();

        Map<LocalDate, Double> revenueByDate = new TreeMap<>();
        Map<Integer, Double> orderTotalMap = new HashMap<>();

        for (Orders o : completed) {
            double orderTotal = calculateOrderTotal(o);
            orderTotalMap.put(o.getId(), orderTotal);

            if (o.getCreateDate() != null) {
                LocalDate day = o.getCreateDate().toLocalDate();
                revenueByDate.merge(day, orderTotal, Double::sum);
            }
        }

        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("revenueByDate", revenueByDate);
        model.addAttribute("orders", completed);
        model.addAttribute("orderTotalMap", orderTotalMap);
        model.addAttribute("activePage", "revenue");
        return "admin-revenue";
    }
}
