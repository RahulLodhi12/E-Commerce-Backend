package com.tcsKart.service;

import com.tcsKart.bean.Product;
import com.tcsKart.bean.ProductImage;
import com.tcsKart.bean.Review;
import com.tcsKart.repository.ProductRepo;
import com.tcsKart.repository.ReviewRepo;


import com.tcsKart.Exception.CustomerNotFoundException;
import com.tcsKart.Exception.ImageFormatException;
import com.tcsKart.Exception.ProductNotFoundException;
import com.tcsKart.bean.Customer;
import com.tcsKart.repository.CustomerRepo;
import com.tcsKart.repository.ProductImageRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class ProductService {

    @Autowired
    ProductRepo productRepo;

    @Autowired
    ReviewRepo reviewRepo;

    @Autowired
    CustomerRepo customerRepo;
    
    @Autowired
    ProductImageRepo productImageRepo;

    
    public List<Product> getAllProducts(){
        return productRepo.findAll();
    }

    
    public List<Product> getProductByName(String name) throws ProductNotFoundException{
        List<Product> productByName = productRepo.findByProductName(name);
    	if(productByName.isEmpty()) {
    		throw new ProductNotFoundException();
    	}
    	return productByName;
    }


    public List<Product> getProductByCategory(String category) throws ProductNotFoundException{
    	List<Product> productByCategory = productRepo.findByCategory(category);
    	if(productByCategory.isEmpty()) {
    		throw new ProductNotFoundException();
    	}
    	return productByCategory;
    }


    public void addProduct(Product product, List<String> imgUrl) throws ImageFormatException{
    	Product saveP = productRepo.save(product);
		
		for(String u: imgUrl) {
			
			if(!(u.contains(".jpg") || u.contains(".png"))) {
				System.out.println("Not uploaded..Only jpg and png format Allowed..");
				throw new ImageFormatException("Only jpg and png format Allowed..");
			}
			
			ProductImage newProductImage = new ProductImage();
			newProductImage.setProduct(saveP);
			newProductImage.setUrl(u);
			
			productImageRepo.save(newProductImage);
		}
    }

    
    public void updateProductByPId(Integer productId, Product product, String imageUrl, Integer imgNum) throws ImageFormatException, ProductNotFoundException{
    	if(productRepo.findById(productId).isEmpty()) {
    		throw new ProductNotFoundException();
    	}
    	
    	product.setProductId(productId);
		List<ProductImage> piList = productImageRepo.findByProductProductId(product.getProductId());
		
		if(!piList.isEmpty() && imgNum<piList.size()) {			
			piList.get(imgNum).setProduct(product);
			
			if(!(imageUrl.contains(".jpg") || imageUrl.contains(".png"))) {
				System.out.println("Not uploaded..Only jpg and png format Allowed..");
				throw new ImageFormatException("Only jpg and png format Allowed..");
			}
			piList.get(imgNum).setUrl(imageUrl);
		}
		else if(piList.isEmpty() && imgNum>=0){ //first image, if imgId<0 -> then image not added.
			ProductImage newProductImage = new ProductImage(); //new Object -> first image
			newProductImage.setProduct(product);
			
			if(!(imageUrl.contains(".jpg") || imageUrl.contains(".png"))) {
				System.out.println("Not uploaded..Only jpg and png format Allowed..");
				throw new ImageFormatException("Only jpg and png format Allowed..");
			}
			newProductImage.setUrl(imageUrl);
			
			piList.add(newProductImage);
			
		}
		product.setProductImageList(piList);
		
		if(productRepo.findById(productId).isPresent()) {	
			productRepo.save(product);
			if(!piList.isEmpty()) productImageRepo.saveAll(piList);
			System.out.println("Update Sucess");
		}
		else {	
			throw new ProductNotFoundException();
		}
    }

  
    public void deleteProductByPId(Integer pId) throws ProductNotFoundException{
    	if(productRepo.findById(pId).isEmpty()) {
    		throw new ProductNotFoundException();
    	}
    	
        productRepo.deleteById(pId);
    }

    
	public void uploadProductImages(Integer id, String url) throws ImageFormatException, ProductNotFoundException {
		Optional<Product> product = productRepo.findById(id);
		if(product.isEmpty()) {
			throw new ProductNotFoundException();
		}
		
		if(!(url.contains(".jpg") || url.contains(".png"))) {
			System.out.println("Not uploaded..Only jpg and png format Allowed..");
			throw new ImageFormatException("Only jpg and png format Allowed..");
		}
			
		List<ProductImage> productImageList = productImageRepo.findByProductProductId(product.get().getProductId());
		if(productImageList.isEmpty()) { //not present in ProductImage
			ProductImage newProductImage = new ProductImage(); //new Object
			newProductImage.setProduct(product.get());
			newProductImage.setUrl(url);
			
			productImageRepo.save(newProductImage);
		}
		else {
			ProductImage newProductImage = new ProductImage(); //new Object
			newProductImage.setProduct(product.get());
			newProductImage.setUrl(url);
			
			productImageList.add(newProductImage);
			
			productImageRepo.save(newProductImage);
		}
	}
    
   
    public void addReview(String customerEmail, Integer pId, String text, Double rating) throws CustomerNotFoundException, ProductNotFoundException{
    	Optional<Customer> customer = customerRepo.findByCustomerEmail(customerEmail);
    	if(customer.isEmpty()) {
    		throw new CustomerNotFoundException();
    	}
    	
    	Optional<Product> product = productRepo.findById(pId);
    	if(product.isEmpty()) {
    		throw new ProductNotFoundException();
    	}
    	
        Review review = new Review();
        System.out.println(product.get().getProductName());
        System.out.println(customer.get().getCustomerEmail());
        review.setCustomer(customer.get());
        review.setProduct(product.get());
        review.setReviewText(text);
        review.setRating(rating);
        reviewRepo.save(review);
    }

}
