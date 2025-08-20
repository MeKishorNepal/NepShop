package com.ecom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.ecom.model.Product;

import com.ecom.model.UserDtls;

@Repository
public interface ProductRepo extends JpaRepository<Product, Integer> ,JpaSpecificationExecutor<Product> {

	 List<Product> findByIsActiveTrue();

	    List<Product> findByCategory(String category);
	    
	    List<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2);

	    Page<Product> findByIsActiveTrue(Pageable pageable);

	    Page<Product> findByCategoryAndIsActiveTrue(String category, Pageable pageable);

		


	    Page<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2, Pageable pageable);

	    Page<Product> findByCategoryAndSubCategoryAndIsActiveTrue(String category, String subCategory, Pageable pageable);

	    Page<Product> findByTitleContainingAndCategoryAndSubCategoryAndIsActiveTrue(String title, String category, String subCategory, Pageable pageable);

	    Page<Product> findByTitleContainingAndCategoryAndIsActiveTrue(String title, String category, Pageable pageable);

	    Page<Product> findByTitleContainingAndIsActiveTrue(String title, Pageable pageable);
	    
	    
	    //for admin module 
	    List<Product> findBySeller(UserDtls seller);

		List<Product> findByTitleContainingAndSeller(String keyword, UserDtls sellerDtls);

		Page<Product> findByTitleContainingAndSeller(String keyword, UserDtls seller, Pageable pageable);

		Page<Product> findBySeller(UserDtls seller, Pageable pageable);

		Page<Product> findByTitleContaining(String ch, Pageable pageable);
		
		//for recommendation
		
		List<Product> findByCategoryAndSubCategory(String category, String subCategory);
		
		


		
		
		
		

		

		


		

	
}