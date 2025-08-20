package com.ecom.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

@Entity
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@Column(length = 500)
	private String title;

	@Column(length = 5000)
	private String description;

	private String category;

	private Double price;

	private int stock;
	
	@Column(length = 500)
    private String subCategory;

	private String image;

	private int discount;
	
	private Double discountPrice;
	
	private Boolean isActive;
	
	@ManyToOne
	@JoinColumn(name = "seller_id", referencedColumnName = "id")
	private UserDtls seller;
	

    // New field to store sizes (comma-separated for simplicity)
    @Column(length = 255)
    private String availableSizes; // Example: "S,M,L,XL" or "38,39,40,41,42"





    

	
	
	
}