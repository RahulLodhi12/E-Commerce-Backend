package com.tcsKart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler{
	
	@ExceptionHandler(value=OrdersListNotFoundException.class)
	public ResponseEntity<Object> OrdersListNotFoundException(OrdersListNotFoundException exception){
		return new ResponseEntity<>("Orders List Not Found..!", HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(value=OrderNotFoundException.class)
	public ResponseEntity<Object> OrderNotFoundException(OrderNotFoundException exception){
		return new ResponseEntity<>("Orders List Not Found..!", HttpStatus.NOT_FOUND);
	}
}