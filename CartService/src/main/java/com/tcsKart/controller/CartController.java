package com.tcsKart.controller;

import com.tcsKart.bean.CartProducts;
import com.tcsKart.exception.CartNotFoundException;
import com.tcsKart.exception.CartProductsNotFoundException;
import com.tcsKart.exception.CustomerNotFoundException;
import com.tcsKart.exception.ProductNotFoundException;
import com.tcsKart.service.CartService;
import com.tcsKart.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {
    
    @Autowired
    CartService cartService;
    
    @Autowired
    JwtUtil jwtUtil;

    @PostMapping("/customer/{productId}") //Need to take the CustomerEmail From JWT Token -> refer the JwtUtil.java
    public void addToCart(@RequestHeader("Authorization") String authHeader, @PathVariable Integer productId) throws CustomerNotFoundException, ProductNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	cartService.addToCart(customerEmail, productId);
    }

    @GetMapping("/customer/viewCart")
    public List<CartProducts> viewCart(@RequestHeader("Authorization") String authHeader) throws CustomerNotFoundException, CartNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	return cartService.viewCart(customerEmail);
    }

    @DeleteMapping("/customer") //remove complete cart
    public void deleteCart(@RequestHeader("Authorization") String authHeader) throws CustomerNotFoundException, CartNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	cartService.deleteCart(customerEmail);
    }

    @DeleteMapping("/customer/{productId}") //remove single product from cart
    public void removeProductFromCart(@RequestHeader("Authorization") String authHeader, @PathVariable Integer productId) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	cartService.removeProductFromCart(customerEmail, productId);
    }

    @PutMapping("/customer/{productId}")
    public void updateQuantity(@RequestHeader("Authorization") String authHeader, @PathVariable Integer productId) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	cartService.updateQuantity(customerEmail, productId);
    }

    @PostMapping("/customer")
    public void placeOrder(@RequestHeader("Authorization") String authHeader) throws CustomerNotFoundException, CartNotFoundException, CartProductsNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	cartService.placeOrder(customerEmail);
    }


}
