package com.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.Favorite;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;

public interface FavoriteRepo extends JpaRepository<Favorite, Long>{
	
	List<Favorite> findByUser(UserDtls user);
    boolean existsByUserAndProduct(UserDtls user, Product product);
	Favorite findByUserAndProduct(UserDtls user, Product product);

}
