package com.ecom.service;

import java.util.List;

import org.springframework.data.domain.Page;


import com.ecom.model.OrderRequest;
import com.ecom.model.ProductOrder;

public interface OrderService {
	
	public void saveOrder(Integer userid,OrderRequest orderRequest ) throws Exception;
	
	public List<ProductOrder> getOrdersByUser(Integer userId);
	
	public ProductOrder updateOrderStatus(Integer id,String st);
	
	public List<ProductOrder> getAllOrders();
	
	public ProductOrder getOrderByOrderId(String orderId);
	
	public Page<ProductOrder> getAllOrdersPagination(Integer pageNo,Integer pageSize);
	
	public boolean deleteOrderById(Integer id);

	public Page<ProductOrder> getOrdersBySeller(Integer sellerId, Integer pageNo, Integer pageSize);
	

	public void updateOrder(ProductOrder order);

	public List<ProductOrder> findOrdersByTransactionUUID(String transactionUUID);
	

	
	
	

	

	


	
	
}
