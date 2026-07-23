package com.example.phonethehouse.Service;

import com.example.phonethehouse.Model.Account;
import com.example.phonethehouse.Model.CartItem;
import com.example.phonethehouse.Model.Orders;

import java.util.Collection;

public interface OrderService {
    Orders checkout(Account user, String address, Collection<CartItem> items);
}
