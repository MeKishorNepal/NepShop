
package com.ecom.service.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import org.springframework.web.multipart.MultipartFile;


import com.ecom.model.Product;

import com.ecom.model.UserDtls;
import com.ecom.repository.CategoryRepo;
import com.ecom.repository.ProductRepo;
import com.ecom.repository.SubCategoryRepository;

import com.ecom.service.ProductService;



@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepo productRepository;
	
	 @Autowired
	 private CategoryRepo categoryRepository;

	 @Autowired
	  private SubCategoryRepository subCategoryRepository;


	

	@Cacheable("products")
	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}
	
	@CacheEvict(value = "products", allEntries = true)  // Clears the cache for "products"
	@Override
	public Product saveProduct(Product product) {
		return productRepository.save(product);
	}
	
	@Override
	public Page<Product> getAllProductsPagination(Integer pageNo, Integer pageSize) {
		Pageable pageable=PageRequest.of(pageNo, pageSize);
		return productRepository.findAll(pageable);
		
	}

	@Override
	public Boolean deleteProduct(Integer id) {
		Product product = productRepository.findById(id).orElse(null);

		if (!ObjectUtils.isEmpty(product)) {
			productRepository.delete(product);
			return true;
		}
		return false;
	}

	@Override
	public Product getProductById(int id) {
		Product product = productRepository.findById(id).orElse(null);
		return product;
	}

	@Override
	public Product updateProduct(Product product, MultipartFile image) {

		Product dbProduct = getProductById(product.getId());

		String imageName = image.isEmpty() ? dbProduct.getImage() : image.getOriginalFilename();

		dbProduct.setTitle(product.getTitle());
		dbProduct.setDescription(product.getDescription());
		dbProduct.setCategory(product.getCategory());
		dbProduct.setPrice(product.getPrice());
		dbProduct.setStock(product.getStock());
		dbProduct.setImage(imageName);
		dbProduct.setIsActive(product.getIsActive());
		dbProduct.setDiscount(product.getDiscount());

		// 5=100*(5/100); 100-5=95
		Double disocunt = product.getPrice() * (product.getDiscount() / 100.0);
		Double discountPrice = product.getPrice() - disocunt;
		dbProduct.setDiscountPrice(discountPrice);

		Product updateProduct = productRepository.save(dbProduct);

		if (!ObjectUtils.isEmpty(updateProduct)) {

			if (!image.isEmpty()) {

				try {
					File saveFile = new ClassPathResource("static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img" + File.separator
							+ image.getOriginalFilename());
					Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			return product;
		}
		return null;
	}

	@Override
	public List<Product> getAllActiveProducts(String category) {
	    if (ObjectUtils.isEmpty(category)) {
	        return productRepository.findByIsActiveTrue();
	    } else {
	        return productRepository.findByCategory(category);
	    }
	}

	@Override
	public List<Product> searchProduct(String ch) {
	    return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch);
	}

	@Override
	public Page<Product> searchProductPagination(Integer pageNo, Integer pageSize, String ch) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, pageable);
	}

	@Override
	public Page<Product> getAllActiveProductPagination(Integer pageNo, Integer pageSize, String category, String subCategory) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    if (!category.isEmpty() && !subCategory.isEmpty()) {
	        return productRepository.findByCategoryAndSubCategoryAndIsActiveTrue(category, subCategory, pageable);
	    } else if (!category.isEmpty()) {
	        return productRepository.findByCategoryAndIsActiveTrue(category, pageable);
	    } else {
	        return productRepository.findByIsActiveTrue(pageable);
	    }
	}

	@Override
	public Page<Product> searchActiveProductPagination(int pageNo, int pageSize, String category, String subCategory, String ch) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    if (!category.isEmpty() && !subCategory.isEmpty()) {
	        return productRepository.findByTitleContainingAndCategoryAndSubCategoryAndIsActiveTrue(ch, category, subCategory, pageable);
	    } else if (!category.isEmpty()) {
	        return productRepository.findByTitleContainingAndCategoryAndIsActiveTrue(ch, category, pageable);
	    } else {
	        return productRepository.findByTitleContainingAndIsActiveTrue(ch, pageable);
	    }
	}

	//admin
	/*
	 * @Override public List<Product> getProductsBySeller(UserDtls seller) { return
	 * productRepository.findBySeller(seller); }
	 */
	// Search products by seller
	public List<Product> searchProductBySeller(String ch, UserDtls seller) {
	    return productRepository.findByTitleContainingAndSeller(ch, seller);
	}

	// Search products by seller with pagination
	public Page<Product> searchProductBySellerPagination(int pageNo, int pageSize, String ch, UserDtls seller) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    return productRepository.findByTitleContainingAndSeller(ch, seller, pageable);
	}

	// Get all products by seller
	public List<Product> getProductsBySeller(UserDtls seller) {
		
	    return productRepository.findBySeller(seller);
	    
	}

	// Get products by seller with pagination
	public Page<Product> getProductsBySellerPagination(int pageNo, int pageSize, UserDtls seller) {
	    Pageable pageable = PageRequest.of(pageNo, pageSize);
	    return productRepository.findBySeller(seller, pageable);
	}

	 @Override
	    public Page<Product> getAllProductsPagination(int pageNo, int pageSize) {
	        Pageable pageable = PageRequest.of(pageNo, pageSize); // Create a pageable object
	        return productRepository.findAll(pageable); // Return paginated products
	    }

	 @Override
	    public Page<Product> searchProductPagination(int pageNo, int pageSize, String ch) {
	        Pageable pageable = PageRequest.of(pageNo, pageSize); // Create a pageable object
	        return productRepository.findByTitleContaining(ch, pageable); // Return paginated search results
	    }
	 
    
	 @Override
	 public List<Product> getSimilarProducts(Product product) {
	     // Get products by both category and subcategory
	     List<Product> recommendedProducts = productRepository.findByCategoryAndSubCategory(product.getCategory(), product.getSubCategory());
	     
	     // Remove the current product from the list of recommended products
	     recommendedProducts.removeIf(p -> p.getId().equals(product.getId()));
	     
	     return recommendedProducts;
	 }



	 





	 




	




	

	

}