package com.example.phonethehouse.Controller;

import com.example.phonethehouse.Model.Account;
import com.example.phonethehouse.Model.OrderDetail;
import com.example.phonethehouse.Model.Orders;
import com.example.phonethehouse.Repository.OrderDetailRepository;
import com.example.phonethehouse.Repository.OrdersRepository;
import com.example.phonethehouse.Service.CartService;
import com.example.phonethehouse.Service.InsufficientStockException;
import com.example.phonethehouse.Service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OderController {

    @Autowired
    CartService cart;

    @Autowired
    OrdersRepository ordersRepo;

    @Autowired
    OrderDetailRepository orderDetailRepo;

    @Autowired
    OrderService orderService;

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model) {
        Account user = (Account) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("items", cart.getItems());
        model.addAttribute("total", cart.getAmount());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String doCheckout(@RequestParam String address,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        Account user = (Account) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        if (cart.getCount() == 0) {
            redirectAttributes.addFlashAttribute("message", "Gio hang dang trong!");
            return "redirect:/cart";
        }

        try {
            Orders savedOrder = orderService.checkout(user, address, cart.getItems());
            cart.clear();
            model.addAttribute("orderId", savedOrder.getId());
            return "order-success";
        } catch (InsufficientStockException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/orders")
    public String orderHistory(HttpSession session, Model model) {
        Account user = (Account) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Orders> orders = ordersRepo.findByAccount(user);
        model.addAttribute("orders", orders);
        return "order-history";
    }

    @GetMapping("/order/{id}")
    public String orderDetail(@PathVariable("id") Integer id,
                              HttpSession session,
                              Model model) {

        Account user = (Account) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Orders order = ordersRepo.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/orders";
        }

        if (!order.getAccount().getUsername().equals(user.getUsername())) {
            return "redirect:/orders";
        }

        List<OrderDetail> items = orderDetailRepo.findByOrder(order);
        model.addAttribute("order", order);
        model.addAttribute("items", items);
        return "order-detail";
    }
}
