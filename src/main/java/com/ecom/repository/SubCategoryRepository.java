package com.ecom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.Category;
import com.ecom.model.SubCategory;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Integer>{
	
	List<SubCategory> findByCategory(Category category);

	SubCategory findByName(String subCategoryName);

	Boolean existsByName(String name);

}
