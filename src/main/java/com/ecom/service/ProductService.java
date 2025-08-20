package com.ecom.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Product;
import com.ecom.model.UserDtls;

public interface ProductService {

	public Product saveProduct(Product product);

	public List<Product> getAllProducts();

	public Boolean deleteProduct(Integer id);

	public Product getProductById(int id);

	public Product updateProduct(Product product, MultipartFile file);

	public List<Product> getAllActiveProducts(String category);
	
	/* public List<Product> searchProduct(String ch); */
	
	public Page<Product> getAllActiveProductPagination(Integer pageNo,Integer pageSize,String category, String subCategory);
	
	public Page<Product> searchProductPagination(Integer pageNo,Integer pageSize,String ch);

	public Page<Product> getAllProductsPagination(Integer pageNo,Integer pageSize);
   
	Page<Product> searchActiveProductPagination(int pageNo, int pageSize, String category, String subCategory, String searchKeyword);
	
	
	//admin
	
	
    Page<Product> getAllProductsPagination(int pageNo, int pageSize);

    List<Product> searchProduct(String ch);
    Page<Product> searchProductPagination(int pageNo, int pageSize, String ch);

    // Seller specific methods
    List<Product> getProductsBySeller(UserDtls seller);
    Page<Product> getProductsBySellerPagination(int pageNo, int pageSize, UserDtls seller);

    List<Product> searchProductBySeller(String ch, UserDtls seller);
    Page<Product> searchProductBySellerPagination(int pageNo, int pageSize, String ch, UserDtls seller);

	public List<Product> getSimilarProducts(Product product);


    
    
    






}