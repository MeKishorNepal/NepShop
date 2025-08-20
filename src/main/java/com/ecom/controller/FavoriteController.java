package com.ecom.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ecom.model.Favorite;
import com.ecom.model.Product;
import com.ecom.model.UserDtls;
import com.ecom.repository.FavoriteRepo;
import com.ecom.repository.ProductRepo;
import com.ecom.repository.UserRepo;

@Controller
@RequestMapping("/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteRepo favoriteRepository;

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private ProductRepo productRepository;
    
    // Endpoint to map the favorites.html page
    @GetMapping("")
    public String index(Model model, Principal principal) {
        // Get the user based on the logged-in principal
        UserDtls user = userRepository.findByEmail(principal.getName());

        // Get all favorite products for the logged-in user
        List<Product> favoriteProducts = favoriteRepository.findByUser(user).stream()
                .map(Favorite::getProduct)
                .collect(Collectors.toList());

        // Add the favorite products to the model so Thymeleaf can display them
        model.addAttribute("favorites", favoriteProducts);

        // Return the name of the view (favorites.html)
        return "Favorites";
    }

    // Endpoint to add a product to the favorites list
    @PostMapping("/add/{productId}")
    @ResponseBody
    public ResponseEntity<String> addFavorite(@PathVariable int productId, Principal principal) {
        UserDtls user = userRepository.findByEmail(principal.getName());
        Product product = productRepository.findById(productId).orElseThrow();

        // Check if the product is already in the favorites list
        if (favoriteRepository.existsByUserAndProduct(user, product)) {
            return ResponseEntity.ok("Already in favorites");
        }

        // Create and save the new favorite
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduct(product);
        favoriteRepository.save(favorite);

        return ResponseEntity.ok("Added to favorites");
    }

    // Endpoint to remove a product from favorites
    @PostMapping("/remove/{productId}")
    @ResponseBody
    public ResponseEntity<String> removeFavorite(@PathVariable int productId, Principal principal) {
        UserDtls user = userRepository.findByEmail(principal.getName());
        Product product = productRepository.findById(productId).orElseThrow();

        // Check if the product exists in the favorites list
        Favorite favorite = favoriteRepository.findByUserAndProduct(user, product);

        if (favorite != null) {
            // Remove the favorite from the database
            favoriteRepository.delete(favorite);
            return ResponseEntity.ok("Removed from favorites");
        }

        return ResponseEntity.status(404).body("Product not found in favorites");
    }
}
