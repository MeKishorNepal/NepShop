package com.ecom.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.ecom.model.SubCategory;

public interface SubCategoryService {
	
	public List<SubCategory> getSubCategoriesByCategory(String categoryName) ;

	public List<SubCategory> getAllSubCategory();

	public Page<SubCategory> getAllSubCategoryPagination(Integer pageNo, Integer pageSize);

	public Boolean existCategory(String name);

	public SubCategory savesubCategory(SubCategory subcategory);

}
