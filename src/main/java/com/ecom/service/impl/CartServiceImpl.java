package com.ecom.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.ecom.model.Cart;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;
import com.ecom.repository.CartRepo;
import com.ecom.repository.CategoryRepo;
import com.ecom.repository.ProductRepo;
import com.ecom.repository.UserRepo;
import com.ecom.service.CartService;

@Service
public class CartServiceImpl implements CartService {

	@Autowired
	private CartRepo cartRepo;
	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private ProductRepo productRepo;
	
	
	@Override
	public Cart saveCart(Integer productId, Integer userId) {
	  UserDtls userDtls=userRepo.findById(userId).get();
	  Product product=productRepo.findById(productId).get();
	  
	  Cart cartStatus=cartRepo.findByProductIdAndUserId(productId, userId);
	  Cart cart=null;
	  if(ObjectUtils.isEmpty(cartStatus)) {
		  
		  cart=new Cart();
		  cart.setProduct(product);
		  cart.setUser(userDtls);
		  cart.setQuantity(1);
		  cart.setTotalPrice(1* product.getDiscountPrice());
	  }else {
		  
		  cart=cartStatus;
		  cart.setQuantity(cart.getQuantity()+1);
		  cart.setTotalPrice(cart.getQuantity()*cart.getProduct().getDiscountPrice());
		  
		  
	  }
	  Cart saveCart=cartRepo.save(cart);
			  
		return saveCart;
	}

	@Override
	public List<Cart> getCartByUser(Integer userId) {
		List<Cart> carts= cartRepo.findByUserId(userId);
		Double totalOrderPrice=0.0;
		
		List<Cart>updateCarts=new ArrayList<Cart>();
		
		for(Cart c:carts) {
		Double totalPrice=(c.getProduct().getDiscountPrice()*c.getQuantity());
		
		c.setTotalPrice(totalPrice);
		totalOrderPrice =totalOrderPrice+totalPrice;
		c.setTotalOrderPrice(totalOrderPrice);
		updateCarts.add(c);
		}
		
		return updateCarts;
	}

	@Override
	public Integer getCountCart(Integer userId) {
		Integer countByUserId=cartRepo.countByUserId(userId);
		return countByUserId;
	}

	@Override
	public void updateQuantity(String sy, Integer cid) {
	    Cart cart = cartRepo.findById(cid).orElseThrow(() -> new RuntimeException("Cart item not found"));
	    int currentQuantity = cart.getQuantity();
	    int availableStock = cart.getProduct().getStock(); 

	    if (sy.equalsIgnoreCase("de")) {
	        // Decrease quantity only if it's greater than 1
	        if (currentQuantity > 1) {
	            cart.setQuantity(currentQuantity - 1);
	            cart.setTotalPrice(cart.getProduct().getDiscountPrice() * cart.getQuantity());
	            cartRepo.save(cart);
	        }
	    } else if (sy.equalsIgnoreCase("in")) {
	        // Increase quantity only if it does not exceed available stock
	        if (currentQuantity < availableStock) {
	            cart.setQuantity(currentQuantity + 1);
	            cart.setTotalPrice(cart.getProduct().getDiscountPrice() * cart.getQuantity());
	            cartRepo.save(cart);
	        }
	    }
	}


	@Override
	public void deleteCartItem(Integer cartId) {
		cartRepo.deleteById(cartId);
		
	}

}
