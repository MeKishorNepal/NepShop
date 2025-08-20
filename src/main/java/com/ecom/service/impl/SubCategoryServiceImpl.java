package com.ecom.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.ecom.model.Category;
import com.ecom.model.SubCategory;
import com.ecom.repository.CategoryRepo;
import com.ecom.repository.SubCategoryRepository;
import com.ecom.service.SubCategoryService;


@Service
public class SubCategoryServiceImpl implements SubCategoryService{
	
	 @Autowired
	 private SubCategoryRepository subCategoryRepository;

	 @Autowired
	 private CategoryRepo categoryRepository;

	@Override
	public List<SubCategory> getSubCategoriesByCategory(String categoryName) {
		
		Category category = categoryRepository.findByName(categoryName);
        return subCategoryRepository.findByCategory(category);
	}

	@Override
	public List<SubCategory> getAllSubCategory() {
	     return subCategoryRepository.findAll();
	}

	@Override
	public Page<SubCategory> getAllSubCategoryPagination(Integer pageNo, Integer pageSize) {
		Pageable pageable=PageRequest.of(pageNo,pageSize);
		return subCategoryRepository.findAll(pageable);
		
		
	}

	@Override
	public Boolean existCategory(String name) {
		return subCategoryRepository.existsByName(name);
	}

	@Override
	public SubCategory savesubCategory(SubCategory subcategory) {
		return subCategoryRepository.save(subcategory);
	}

}
