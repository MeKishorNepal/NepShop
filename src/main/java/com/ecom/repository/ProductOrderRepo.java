package com.ecom.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecom.model.ProductOrder;

public interface ProductOrderRepo extends JpaRepository<ProductOrder, Integer> {

	List<ProductOrder> findByUserId(Integer userId);

	ProductOrder findByOrderId(String orderId);

	// Fetch orders where the product's seller matches the logged-in seller's ID
    @Query("SELECT po FROM ProductOrder po WHERE po.product.seller.id = :sellerId")
    Page<ProductOrder> findOrdersBySellerId(@Param("sellerId") Integer sellerId, Pageable pageable);

	List<ProductOrder> findByTransactionUUID(String transactionUUID);



}
