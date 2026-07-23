package com.example.phonethehouse.Controller;

import com.example.phonethehouse.Model.CartItem;
import com.example.phonethehouse.Model.Phone;
import com.example.phonethehouse.Repository.PhoneRepository;
import com.example.phonethehouse.Service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    CartService cart;

    @Autowired
    PhoneRepository phoneRepo;

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("items", cart.getItems());
        model.addAttribute("total", cart.getAmount());
        model.addAttribute("count", cart.getCount());
        return "cart";
    }

    @PostMapping("/add/{id}")
    public String add(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        Phone phone = phoneRepo.findById(id).orElse(null);
        if (phone == null) {
            redirectAttributes.addFlashAttribute("message", "San pham khong ton tai.");
            return "redirect:/cart";
        }

        try {
            CartItem item = new CartItem(
                    phone.getId(),
                    phone.getName(),
                    phone.getImage(),
                    phone.getPrice(),
                    1
            );
            cart.add(item);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam("id") Integer id,
                         @RequestParam("qty") Integer qty,
                         RedirectAttributes redirectAttributes) {
        try {
            cart.update(id, qty);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String remove(@PathVariable("id") Integer id) {
        cart.remove(id);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear() {
        cart.clear();
        return "redirect:/cart";
    }
}
