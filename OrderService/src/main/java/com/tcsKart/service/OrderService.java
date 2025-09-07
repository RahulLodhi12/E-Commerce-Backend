package com.tcsKart.service;

import com.tcsKart.bean.OrderHistory;
import com.tcsKart.bean.Orders;
import com.tcsKart.exception.OrderNotFoundException;
import com.tcsKart.exception.OrdersListNotFoundException;
import com.tcsKart.repository.OrderHistoryRepo;
import com.tcsKart.repository.OrderProductsRepo;
import com.tcsKart.repository.OrderRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
public class OrderService {

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    OrderProductsRepo orderProductsRepo;

    @Autowired
    OrderHistoryRepo orderHistoryRepo;

    
    public List<OrderHistory> getOrderHistoryByCustomerEmail(String customerEmail) throws OrdersListNotFoundException{
        List<Orders> ordersList = orderRepo.findByCustomerCustomerEmail(customerEmail);
        if(ordersList.isEmpty()){
            throw new OrdersListNotFoundException();
        }

        return orderHistoryRepo.findByOrdersCustomerCustomerEmail(customerEmail);
    }

    
    public List<Orders> getAllOrders(){
        return orderRepo.findAll();
    }

    
    public List<Orders> checkOrderStatus(String customerEmail) throws OrdersListNotFoundException{
        List<Orders> ordersList = orderRepo.findByCustomerCustomerEmail(customerEmail);
        if(ordersList.isEmpty()){
        	throw new OrdersListNotFoundException();
        }

        return ordersList;
    }

    
    public Optional<Orders> getStatusByOrderId(Integer orderId) throws OrderNotFoundException{
        Optional<Orders> orderById = orderRepo.findById(orderId);
        if(orderById.isEmpty()) {
        	throw new OrderNotFoundException();
        }
        
        return orderById;
    }

    
    public void updateOrderStatus(Integer orderId, String status) throws OrderNotFoundException{
        Optional<Orders> order = orderRepo.findById(orderId);
        if(order.isEmpty()) {
        	throw new OrderNotFoundException();
        }
        
        order.get().setStatus(status);
        orderRepo.save(order.get());
    }

}
