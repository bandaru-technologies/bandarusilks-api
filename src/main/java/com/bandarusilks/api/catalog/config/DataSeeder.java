package com.bandarusilks.api.catalog.config;

import com.bandarusilks.api.catalog.model.Category;
import com.bandarusilks.api.catalog.model.Product;
import com.bandarusilks.api.catalog.repository.CategoryRepository;
import com.bandarusilks.api.catalog.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a starter catalog on first boot (only if the product table is empty)
 * so the storefront isn't empty out of the box. The seeded {@code imageUrls}
 * are not real Bandaru Silks product photography; the frontend intentionally
 * shows a "Coming Soon" placeholder instead of these URLs until real photos
 * are uploaded.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        Category kanchipuram = category("Kanchipuram Silk", "kanchipuram-silk",
                "Rich zari-bordered silks woven in the Kanchipuram tradition.");
        Category banarasi = category("Banarasi Silk", "banarasi-silk",
                "Opulent brocade sarees with intricate Banarasi weaves.");
        Category cotton = category("Cotton Handloom", "cotton-handloom",
                "Breathable, everyday handloom cotton sarees.");
        Category designer = category("Designer & Party Wear", "designer-party-wear",
                "Contemporary designer sarees for weddings and celebrations.");
        Category blouse = category("Blouse Materials", "blouse-materials",
                "Matching and contrast silk blouse piece fabrics.");
        Category women = category("Women's Ethnic Wear", "women-ethnic-wear",
                "Kurtas, salwar suits and dupattas for everyday and festive wear.");
        Category men = category("Men's Ethnic Wear", "men-ethnic-wear",
                "Dhotis, kurtas and angavastrams for traditional occasions.");

        seedProduct(kanchipuram, "Royal Peacock Kanchipuram Silk Saree", "royal-peacock-kanchipuram-silk-saree",
                "Handwoven pure silk saree with a traditional peacock-motif zari border.",
                new BigDecimal("8999"), new BigDecimal("11999"), "Pure Silk", "Maroon", 12, true, 1);
        seedProduct(kanchipuram, "Temple Border Kanchipuram Silk Saree", "temple-border-kanchipuram-silk-saree",
                "Classic temple-border silk saree with a rich gold zari pallu.",
                new BigDecimal("9499"), new BigDecimal("12499"), "Pure Silk", "Green", 8, true, 2);
        seedProduct(banarasi, "Banarasi Brocade Silk Saree", "banarasi-brocade-silk-saree",
                "Intricately woven Banarasi brocade saree with a contrast blouse piece.",
                new BigDecimal("6499"), new BigDecimal("8499"), "Banarasi Silk", "Wine", 15, true, 3);
        seedProduct(banarasi, "Banarasi Georgette Silk Saree", "banarasi-georgette-silk-saree",
                "Lightweight georgette-silk blend with delicate Banarasi weaves.",
                new BigDecimal("4999"), null, "Georgette Silk", "Blush Pink", 20, false, 4);
        seedProduct(cotton, "Handloom Cotton Saree", "handloom-cotton-saree",
                "Soft, breathable handloom cotton saree for everyday elegance.",
                new BigDecimal("1799"), new BigDecimal("2299"), "Cotton", "Mustard", 30, true, 5);
        seedProduct(cotton, "Ikat Cotton Handloom Saree", "ikat-cotton-handloom-saree",
                "Traditional Ikat-dyed cotton handloom saree with geometric patterns.",
                new BigDecimal("2199"), null, "Cotton", "Indigo", 18, false, 6);
        seedProduct(designer, "Designer Sequin Party Wear Saree", "designer-sequin-party-wear-saree",
                "Statement sequin-embellished saree for weddings and parties.",
                new BigDecimal("5499"), new BigDecimal("6999"), "Georgette", "Black", 10, true, 7);
        seedProduct(designer, "Wedding Collection Bridal Silk Saree", "wedding-collection-bridal-silk-saree",
                "Heavy bridal silk saree with intricate zari and stone work.",
                new BigDecimal("14999"), new BigDecimal("18999"), "Pure Silk", "Red", 6, true, 8);
        seedProduct(blouse, "Raw Silk Blouse Material", "raw-silk-blouse-material",
                "Unstitched raw silk blouse piece, perfect for custom tailoring.",
                new BigDecimal("899"), null, "Raw Silk", "Gold", 40, false, 9);
        seedProduct(blouse, "Embroidered Silk Blouse Material", "embroidered-silk-blouse-material",
                "Hand-embroidered silk blouse piece with mirror work detailing.",
                new BigDecimal("1299"), new BigDecimal("1599"), "Silk", "Teal", 25, false, 10);
        seedProduct(women, "Anarkali Silk Salwar Suit", "anarkali-silk-salwar-suit",
                "Floor-length Anarkali suit in pure silk with dupatta.",
                new BigDecimal("3499"), new BigDecimal("4299"), "Silk", "Maroon", 15, true, 11);
        seedProduct(women, "Cotton Kurta with Palazzo Set", "cotton-kurta-palazzo-set",
                "Comfortable everyday cotton kurta and palazzo set.",
                new BigDecimal("1499"), null, "Cotton", "Mustard Yellow", 25, false, 12);
        seedProduct(men, "Pure Silk Dhoti with Zari Border", "pure-silk-dhoti-zari-border",
                "Traditional pure silk dhoti with a gold zari border, ideal for weddings and poojas.",
                new BigDecimal("2199"), new BigDecimal("2699"), "Pure Silk", "Cream", 20, true, 13);
        seedProduct(men, "Silk Kurta & Angavastram Set", "silk-kurta-angavastram-set",
                "Matching silk kurta and angavastram set for festive occasions.",
                new BigDecimal("2899"), null, "Silk", "Beige", 18, false, 14);

        // Extra bulk-generated variants per category so listing pages have
        // enough products to paginate/scroll through during testing.
        seedBulk(kanchipuram, "kanchipuram-silk-saree", "Kanchipuram Silk Saree", new BigDecimal("7999"));
        seedBulk(banarasi, "banarasi-silk-saree", "Banarasi Silk Saree", new BigDecimal("5999"));
        seedBulk(cotton, "cotton-handloom-saree", "Cotton Handloom Saree", new BigDecimal("1999"));
        seedBulk(designer, "designer-party-wear-saree", "Designer Party Wear Saree", new BigDecimal("5999"));
        seedBulk(blouse, "silk-blouse-material", "Silk Blouse Material", new BigDecimal("999"));
        seedBulk(women, "womens-ethnic-wear-set", "Women's Ethnic Wear Set", new BigDecimal("1999"));
        seedBulk(men, "mens-ethnic-wear-set", "Men's Ethnic Wear Set", new BigDecimal("2199"));
    }

    private static final List<String> BULK_COLORS = List.of(
            "Maroon", "Emerald Green", "Royal Blue", "Mustard Yellow", "Wine Red",
            "Teal", "Peach", "Beige", "Charcoal Grey", "Coral Pink");

    /** Generates 10 additional products for a category so shop/listing pages have enough items to paginate. */
    private void seedBulk(Category category, String slugBase, String displayName, BigDecimal basePrice) {
        for (int i = 1; i <= 10; i++) {
            String color = BULK_COLORS.get((i - 1) % BULK_COLORS.size());
            String slug = slugBase + "-" + i;
            BigDecimal price = basePrice.add(BigDecimal.valueOf(i * 150L));
            BigDecimal mrp = i % 2 == 0 ? price.add(BigDecimal.valueOf(500)) : null;
            int stock = 10 + (i * 3) % 25;
            seedProduct(category, displayName + " - " + color, slug,
                    displayName + " in a rich " + color.toLowerCase() + " shade.",
                    price, mrp, "Silk Blend", color, stock, i == 1, 100 + i);
        }
    }

    private Category category(String name, String slug, String description) {
        Category category = new Category();
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(description);
        category.setImageUrl("https://picsum.photos/seed/" + slug + "/600/400");
        return categoryRepository.save(category);
    }

    private void seedProduct(Category category, String name, String slug, String description, BigDecimal price,
                              BigDecimal mrp, String fabric, String color, int stock, boolean featured, int seed) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setSlug(slug);
        product.setDescription(description);
        product.setPrice(price);
        product.setMrp(mrp);
        product.setFabric(fabric);
        product.setColor(color);
        product.setStockQuantity(stock);
        product.setFeatured(featured);
        product.setImageUrls(List.of(
                "https://picsum.photos/seed/" + slug + "-1/800/1000",
                "https://picsum.photos/seed/" + slug + "-2/800/1000"));
        productRepository.save(product);
    }
}
