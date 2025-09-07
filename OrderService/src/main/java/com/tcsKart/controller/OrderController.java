package com.tcsKart.controller;

import com.tcsKart.bean.OrderHistory;
import com.tcsKart.bean.Orders;
import com.tcsKart.exception.OrderNotFoundException;
import com.tcsKart.exception.OrdersListNotFoundException;
import com.tcsKart.service.OrderService;
import com.tcsKart.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    OrderService orderService;
    
    @Autowired
    JwtUtil jwtUtil;
    
    @GetMapping("/customer/orderHistory")
    public List<OrderHistory> getOrderHistoryByCustomerEmail(@RequestHeader("Authorization") String authHeader) throws OrdersListNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	return orderService.getOrderHistoryByCustomerEmail(customerEmail);
    }

    @GetMapping("/admin/allOrders")
    public List<Orders> getAllOrders(){
    	return orderService.getAllOrders();
    }

    @GetMapping("/customer/orderStatus")
    public List<Orders> checkOrderStatus(@RequestHeader("Authorization") String authHeader) throws OrdersListNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	return orderService.checkOrderStatus(customerEmail);
    }

    @GetMapping("/admin/status/{orderId}")
    public Optional<Orders> getStatusByOrderId(@PathVariable Integer orderId) throws OrderNotFoundException{
    	return orderService.getStatusByOrderId(orderId);
    }

    @PostMapping("/admin/status/{orderId}/{status}")
    public void updateOrderStatus(@PathVariable Integer orderId, @PathVariable String status) throws OrderNotFoundException{
    	orderService.updateOrderStatus(orderId, status);
    }

}
