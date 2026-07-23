package com.example.phonethehouse.Service;

import com.example.phonethehouse.Model.Account;
import com.example.phonethehouse.Model.CartItem;
import com.example.phonethehouse.Model.OrderDetail;
import com.example.phonethehouse.Model.Orders;
import com.example.phonethehouse.Model.Phone;
import com.example.phonethehouse.Repository.OrderDetailRepository;
import com.example.phonethehouse.Repository.OrdersRepository;
import com.example.phonethehouse.Repository.PhoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Collection;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrdersRepository ordersRepo;

    @Autowired
    private OrderDetailRepository orderDetailRepo;

    @Autowired
    private PhoneRepository phoneRepo;

    @Override
    @Transactional
    public Orders checkout(Account user, String address, Collection<CartItem> items) {
        Orders order = new Orders();
        order.setAccount(user);
        order.setAddress(address);
        order.setCreateDate(Date.valueOf(LocalDate.now()));
        order.setStatus("PENDING");
        Orders savedOrder = ordersRepo.save(order);

        for (CartItem item : items) {
            Phone phone = phoneRepo.findById(item.getPhoneId()).orElse(null);
            if (phone == null) {
                throw new IllegalArgumentException("Phone not found: " + item.getPhoneId());
            }

            int available = phone.getQuantity() != null ? phone.getQuantity() : 0;
            if (available < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Not enough stock for " + phone.getName() + ". Available: " + available
                );
            }

            OrderDetail od = new OrderDetail();
            od.setOrder(savedOrder);
            od.setPhone(phone);
            od.setPrice(item.getPrice());
            od.setQuantity(item.getQuantity());
            orderDetailRepo.save(od);

            phone.setQuantity(available - item.getQuantity());
            phoneRepo.save(phone);
        }

        return savedOrder;
    }
}
