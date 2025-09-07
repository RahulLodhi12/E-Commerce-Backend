package com.tcsKart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler{
	
	@ExceptionHandler(value=ProductNotFoundException.class)
	public ResponseEntity<Object> ProductNotFoundException(ProductNotFoundException exception){
		return new ResponseEntity<>("Product Not Found..!", HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(value=CustomerNotFoundException.class)
	public ResponseEntity<Object> CustomerNotFoundException(CustomerNotFoundException exception){
		return new ResponseEntity<>("Customer Not Found..!", HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(value=CartNotFoundException.class)
	public ResponseEntity<Object> CartNotFoundException(CartNotFoundException exception){
		return new ResponseEntity<>("Cart Not Found..!", HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(value=CartProductsNotFoundException.class)
	public ResponseEntity<Object> CartProductsNotFoundException(CartProductsNotFoundException exception){
		return new ResponseEntity<>("Cart Products Not Found..!", HttpStatus.NOT_FOUND);
	}
}