package com.tcsKart.controller;

import com.tcsKart.bean.Product;
import com.tcsKart.service.ProductService;
import com.tcsKart.util.JwtUtil;
import com.tcsKart.Exception.CustomerNotFoundException;
import com.tcsKart.Exception.ImageFormatException;
import com.tcsKart.Exception.ProductNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@SecurityRequirement(name="bearerAuth")
@RestController
@RequestMapping("/product")
public class ProductController {
  
    @Autowired
    ProductService productService;
    
    @Autowired
    JwtUtil jwtUtil;

    @GetMapping("/product")
    public List<Product> getAllProducts(){
        return productService.getAllProducts();
    }

    @GetMapping("/product/name/{name}")
    public List<Product> getProductByName(@PathVariable String name) throws ProductNotFoundException{
    	return productService.getProductByName(name);
    }

    @GetMapping("/product/category/{category}")
    public List<Product> getProductByCategory(@PathVariable String category) throws ProductNotFoundException{
    	return productService.getProductByCategory(category);
    }

    @PostMapping("/admin/product")
    public void addProduct(@RequestBody Product product, @RequestParam List<String> imgUrl) throws ImageFormatException{
    	productService.addProduct(product,imgUrl);
    }

    @PutMapping("/admin/product/{productId}")
    public void updateProductByPId(@PathVariable Integer productId, @RequestBody Product product, @RequestParam String imageUrl, @RequestParam Integer imgNum) throws ImageFormatException, ProductNotFoundException{
    	productService.updateProductByPId(productId, product, imageUrl, imgNum);
    }

    @DeleteMapping("/admin/product/{pId}")
    public void deleteProductByPId(@PathVariable Integer pId) throws ProductNotFoundException{
    	productService.deleteProductByPId(pId);
    }

    @PostMapping("/admin/product/{id}/image")
	public void uploadProductImages(@PathVariable Integer id, @RequestParam String url) throws ImageFormatException, ProductNotFoundException {
    	productService.uploadProductImages(id, url);
	}
    
    @PostMapping("/customer/review/{pId}")
    public void addReview(@RequestHeader("Authorization") String authHeader, @PathVariable Integer pId, @RequestParam String text, @RequestParam Double rating) throws CustomerNotFoundException, ProductNotFoundException{
    	String token = authHeader.substring(7);
    	String customerEmail = jwtUtil.extractUsername(token);
    	
    	productService.addReview(customerEmail, pId, text, rating);
    }

}
