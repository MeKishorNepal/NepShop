
import org.springframework.stereotype.Service;
import com.ecom.model.SubCategory;
import com.ecom.model.Product;

import java.util.*;
import java.util.stream.Collectors;
import com.ecom.repository.ProductRepo;

@Service
public class RecommendationService {

    private final ProductRepo productRepository;

    // Weights
    private static final double CATEGORY_WEIGHT = 3.0;
    private static final double TAG_WEIGHT = 1.5;
    private static final double PRICE_WEIGHT = 2.0;
    private static final double PRICE_THRESHOLD = 500.0;

    public RecommendationService(ProductRepo productRepository) {
        this.productRepository = productRepository;
    }
    public List<Product> getRecommendations(Integer productId, int topK) {
        // Step 1: Fetch target product
        Product target = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Step 2: Fetch all other products (excluding the target)
        List<Product> candidates = productRepository.findAll().stream()
                .filter(p -> !p.getId().equals(productId))
                .collect(Collectors.toList());

        // Step 3: Compute scores for each candidate
        Map<Product, Double> scoredProducts = new HashMap<>();
        for (Product candidate : candidates) {
            double score = calculateScore(target, candidate);
            scoredProducts.put(candidate, score);
        }

        // Step 4: Sort by score (desc), then tie-break by rating/price diff
        return scoredProducts.entrySet().stream()
                .sorted((e1, e2) -> {
                    int cmp = Double.compare(e2.getValue(), e1.getValue()); // highest first
                    if (cmp == 0) {
                        // tie-break: higher rating first, then closer price
                        double r1 = e1.getKey().getRating();
                        double r2 = e2.getKey().getRating();
                        if (r1 != r2) {
                            return Double.compare(r2, r1);
                        }
                        double diff1 = Math.abs(e1.getKey().getPrice() - target.getPrice());
                        double diff2 = Math.abs(e2.getKey().getPrice() - target.getPrice());
                        return Double.compare(diff1, diff2);
                    }
                    return cmp;
                })
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Calculate similarity score between target and candidate product.
     */
    private double calculateScore(Product target, Product candidate) {
        double score = 0.0;

        // Category match
        if (target.getCategory().equalsIgnoreCase(candidate.getCategory())) {
            score += CATEGORY_WEIGHT;
        }

        // Tag overlap
        Set<String> targetTags = toTagSet(target.getTags());
        Set<String> candidateTags = toTagSet(candidate.getTags());
        targetTags.retainAll(candidateTags);
        score += targetTags.size() * TAG_WEIGHT;

        // Price similarity
        double priceDiff = Math.abs(target.getPrice() - candidate.getPrice());
        if (priceDiff <= PRICE_THRESHOLD) {
            score += PRICE_WEIGHT;
        }

        return score;
    }

    /**
     * Convert comma-separated tags to a lowercase set.
     */
    private Set<String> toTagSet(String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return new HashSet<>();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
