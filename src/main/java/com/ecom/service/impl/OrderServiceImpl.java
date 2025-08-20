package com.ecom.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.ecom.model.Cart;
import com.ecom.model.OrderAddress;
import com.ecom.model.OrderRequest;
import com.ecom.model.Product;
import com.ecom.model.ProductOrder;
import com.ecom.repository.CartRepo;
import com.ecom.repository.ProductOrderRepo;
import com.ecom.repository.ProductRepo;
import com.ecom.service.OrderService;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;

@Service
public class OrderServiceImpl implements OrderService {
	
	@Autowired
	private ProductOrderRepo orderRepo;
	
	@Autowired
	private CartRepo cartRepo;
	
	@Autowired
	private ProductRepo productRepo;
	
	@Autowired
	CommonUtil commonUtil;

	@Override
	public void saveOrder(Integer userId, OrderRequest orderRequest) throws Exception {
	    List<Cart> carts = cartRepo.findByUserId(userId);
	    List<ProductOrder> productOrders = new ArrayList<>();

	    for (Cart cart : carts) {
	        ProductOrder order = new ProductOrder();
	        order.setOrderId(UUID.randomUUID().toString());
	        order.setOrderDate(LocalDate.now());

	        order.setProduct(cart.getProduct());
	        order.setPrice(cart.getProduct().getDiscountPrice());

	        order.setQuantity(cart.getQuantity());
	        order.setUser(cart.getUser());

	        order.setStatus(OrderStatus.IN_PROGRESS.getName());
	        order.setPaymentType(orderRequest.getPaymentType());
	        order.setPaymentStatus(orderRequest.getPaymentStatus());

	        OrderAddress address = new OrderAddress();
	        address.setFirstName(orderRequest.getFirstName());
	        address.setLastName(orderRequest.getLastName());
	        address.setEmail(orderRequest.getEmail());
	        address.setMobileNo(orderRequest.getMobileNo());
	        address.setAddress(orderRequest.getAddress());
	       

	        order.setOrderAddress(address);
	        ProductOrder savedOrder = orderRepo.save(order);

	        productOrders.add(savedOrder);
	    }

	    // Send a single email for all products in the order
	    //commonUtil.sendMailForProductOrders(productOrders,"success");
	}
	
	


	@Override
	public void updateOrder(ProductOrder order) {
		orderRepo.save(order);
		
	}

	



	@Override
	public List<ProductOrder> getOrdersByUser(Integer userId) {
	  List<ProductOrder>orders=orderRepo.findByUserId(userId);
		return orders;
	}

	@Override
	public ProductOrder updateOrderStatus(Integer id, String st) {
		Optional<ProductOrder> findById=orderRepo.findById(id);
		
		if(findById.isPresent()) {
			ProductOrder productOrder=findById.get();
			productOrder.setStatus(st);
			ProductOrder updateOrder=orderRepo.save(productOrder);
			return updateOrder;
		}
		return null;
	}

	@Override
	public List<ProductOrder> getAllOrders() {
		return orderRepo.findAll();
		
	}
	
	@Override
	public Page<ProductOrder> getAllOrdersPagination(Integer pageNo, Integer pageSize) {
		PageRequest pageable=PageRequest.of(pageNo, pageSize);
		return orderRepo.findAll(pageable);
	}

	@Override
	public ProductOrder getOrderByOrderId(String orderId) {
		ProductOrder findByOrder=orderRepo.findByOrderId(orderId);
		return findByOrder;
	}

	@Override
	public boolean deleteOrderById(Integer id) {
		 try {
	            orderRepo.deleteById(id); // Delete the order by its ID
	            return true; // Return true if deletion was successful
	        } catch (Exception e) {
	            // Log the exception if needed and return false if deletion fails
	            System.err.println("Error deleting order with ID: " + id + ". Exception: " + e.getMessage());
	            return false;
	    
	
	}
	}

	@Override
	public Page<ProductOrder> getOrdersBySeller(Integer sellerId, Integer pageNo, Integer pageSize) {
	    PageRequest pageable = PageRequest.of(pageNo, pageSize);
	    return orderRepo.findOrdersBySellerId(sellerId, pageable);  // Call the repository method for fetching orders by sellerId
	}





	@Override
	public List<ProductOrder> findOrdersByTransactionUUID(String transactionUUID) {
		return orderRepo.findByTransactionUUID(transactionUUID);
	}









	


	


}
