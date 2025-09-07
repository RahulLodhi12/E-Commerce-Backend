package com.tcsKart.service;

import com.tcsKart.bean.Cart;
import com.tcsKart.bean.CartProducts;
import com.tcsKart.repository.CartProductsRepo;
import com.tcsKart.repository.CartRepo;
import com.tcsKart.bean.OrderHistory;
import com.tcsKart.bean.OrderProducts;
import com.tcsKart.bean.Orders;
import com.tcsKart.repository.OrderHistoryRepo;
import com.tcsKart.repository.OrderProductsRepo;
import com.tcsKart.repository.OrderRepo;
import com.tcsKart.bean.Product;
import com.tcsKart.exception.CartNotFoundException;
import com.tcsKart.exception.CartProductsNotFoundException;
import com.tcsKart.exception.CustomerNotFoundException;
import com.tcsKart.exception.ProductNotFoundException;
import com.tcsKart.repository.ProductRepo;
import com.tcsKart.bean.Customer;
import com.tcsKart.repository.CustomerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cart")
public class CartService {

    @Autowired
    CustomerRepo customerRepo;

    @Autowired
    ProductRepo productRepo;

    @Autowired
    CartRepo cartRepo;

    @Autowired
    CartProductsRepo cartProductsRepo;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    OrderProductsRepo orderProductsRepo;

    @Autowired
    OrderHistoryRepo orderHistoryRepo;

    @Autowired
    JavaMailSender javaMailSender;

    
    public void addToCart(String customerEmail, Integer productId) throws CustomerNotFoundException, ProductNotFoundException {
        Optional<Customer> customer = customerRepo.findByCustomerEmail(customerEmail);
        if(customer.isEmpty()) {
            throw new CustomerNotFoundException();
        }

        Optional<Product> product = productRepo.findById(productId);
        if(product.isEmpty()) {
            throw new ProductNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomer(customer.get());
        if(cart.isEmpty()){
            Cart newCart = new Cart();
            newCart.setCustomer(customer.get());
            cart = Optional.of(cartRepo.save(newCart));
        }

        CartProducts cartProducts = new CartProducts();
        cartProducts.setCart(cart.get());
        cartProducts.setProduct(product.get());
        cartProducts.setQuantity(1);
        cartProductsRepo.save(cartProducts);
    }

   
    public List<CartProducts> viewCart(String customerEmail) throws CustomerNotFoundException, CartNotFoundException{
        Optional<Customer> customer = customerRepo.findById(customerEmail);
        if(customer.isEmpty()){
            throw new CustomerNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomerCustomerEmail(customerEmail);
        if(cart.isEmpty()){
            throw new CartNotFoundException();
        }

        int cartId = cart.get().getCartId();
        return cartProductsRepo.findByCartCartId(cartId);
    }

    
    public void deleteCart(String customerEmail) throws CustomerNotFoundException, CartNotFoundException{
        Optional<Customer> customer = customerRepo.findById(customerEmail);
        if(customer.isEmpty()){
            throw new CustomerNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomerCustomerEmail(customerEmail);
        if(cart.isEmpty()){
            throw new CartNotFoundException();
        }

        int cartId = cart.get().getCartId();
        cartRepo.deleteById(cartId);
    }

    
    public void removeProductFromCart(String customerEmail, Integer productId) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
        Optional<Customer> customer = customerRepo.findById(customerEmail);
        if(customer.isEmpty()){
            throw new CustomerNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomerCustomerEmail(customerEmail);
        if(cart.isEmpty()){
            throw new CartNotFoundException();
        }

        int cartId = cart.get().getCartId();
        Optional<CartProducts> cartProducts = cartProductsRepo.findByCartCartIdAndProductProductId(cartId,productId);
        if(cartProducts.isEmpty()){
            throw new CartProductsNotFoundException();
        }
        cartProductsRepo.deleteById(cartProducts.get().getCartProductId());
    }

    
    public void updateQuantity(String customerEmail, Integer productId) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
        Optional<Customer> customer = customerRepo.findById(customerEmail);
        if(customer.isEmpty()){
            throw new CustomerNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomerCustomerEmail(customerEmail);
        if(cart.isEmpty()){
            throw new CartNotFoundException();
        }

        int cartId = cart.get().getCartId();
        Optional<CartProducts> cartProducts = cartProductsRepo.findByCartCartIdAndProductProductId(cartId,productId);
        if(cartProducts.isEmpty()){
            throw new CartProductsNotFoundException();
        }

        int currentQty = cartProducts.get().getQuantity();
        cartProducts.get().setQuantity(currentQty+1);
        cartProductsRepo.save(cartProducts.get());
    }

    
    public void placeOrder(String customerEmail) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
        Optional<Customer> customer = customerRepo.findById(customerEmail);
        if(customer.isEmpty()){
            throw new CustomerNotFoundException();
        }

        Optional<Cart> cart = cartRepo.findByCustomerCustomerEmail(customerEmail);
        if(cart.isEmpty()){
            throw new CartNotFoundException();
        }

        int cartId = cart.get().getCartId();
        List<CartProducts> cartProducts = cartProductsRepo.findByCartCartId(cartId);
        if(cartProducts.isEmpty()){
            throw new CartProductsNotFoundException();
        }

        Orders orders = new Orders();
        List<OrderProducts> orderProductsList = new ArrayList<>();

        orders.setCustomer(customer.get());
        orders.setStatus("pending");

        Double amt=0.0;
        for(CartProducts cp: cartProducts){
            OrderProducts op = new OrderProducts();
            int pId = cp.getProduct().getProductId();
            Optional<Product> product = productRepo.findById(pId);
            int qty = cp.getQuantity();

            int stock = product.get().getQuantity();
            int rem = stock-qty;
            if(rem<5){
                System.out.println("Low-Stock..!!");
                //sending a alert..
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setFrom("amankumarsharma877@gmail.com");
                msg.setTo("rahullodhi8900@gmail.com"); //admin
                msg.setText("Low-Stock: Check Product: " + cp.getProduct().getProductName() + " " + cp.getProduct().getProductId());
                msg.setSubject("Low-Stock Alert..!");

                javaMailSender.send(msg);
            }
            product.get().setQuantity(rem);

            op.setQuantity(qty);
            op.setProduct(product.get());
            op.setOrders(orders);
            //Calculating Total Amount
            while(qty>0){
                amt+=product.get().getPrice();
                qty--;
            }
            orderProductsList.add(op);
        }
        orders.setAmount(amt);
        orders.setOrderProductsList(orderProductsList);
        orderRepo.save(orders);

        for(CartProducts cp: cartProducts){
            OrderProducts orderProducts = new OrderProducts();
            orderProducts.setOrders(orders);
            orderProducts.setProduct(cp.getProduct());
            orderProducts.setQuantity(cp.getQuantity());
            orderProductsRepo.save(orderProducts);
        }

        OrderHistory orderHistory = new OrderHistory();
//        orderHistory.setOrderProductsList(orderProductsList);
        orderHistory.setOrders(orders);
        orderHistory.setAmount(orders.getAmount());
        orderHistory.setDate(orders.getDate());
        orderHistoryRepo.save(orderHistory);

        System.out.println("1..");
        
        cartProductsRepo.deleteByCartCartId(cartId);
        cartRepo.deleteById(cartId);
        
        System.out.println("2..");


        //sending a mail
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("amankumarsharma877@gmail.com");
        message.setTo(customerEmail);
        message.setText("order is placed..");
        message.setSubject("Order is Placed..");

        javaMailSender.send(message);
        System.out.println("Mail sent successfully...");
    }


}
