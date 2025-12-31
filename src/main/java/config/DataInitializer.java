package config;

import model.Category;
import model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import repository.CategoryRepository;
import repository.ItemRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired
    private ItemRepository itemRepo;
    
    @Autowired
    private Environment env;

    @Override
    @Transactional
    public void run(String... args) {
        // Check if data should be initialized
        String initData = env.getProperty("INIT_DATA", "false");
        if (!"true".equalsIgnoreCase(initData)) {
            logger.info("Data initialization skipped. Set INIT_DATA=true to initialize.");
            return;
        }
        
        logger.info("Starting data initialization...");
        
        // Check if data already exists
        if (categoryRepo.count() > 0) {
            logger.info("Data already exists. Skipping initialization.");
            return;
        }
        
        // Create 2000 categories
        logger.info("Creating 2000 categories...");
        List<Category> categories = new ArrayList<>();
        for (int i = 1; i <= 2000; i++) {
            Category cat = new Category();
            cat.setCode(String.format("CAT%04d", i));
            cat.setName("Category " + String.format("%04d", i));
            cat.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            categories.add(cat);
        }
        categoryRepo.saveAll(categories);
        logger.info("Created {} categories", categories.size());
        
        // Create 100000 items (~50 per category)
        logger.info("Creating 100000 items...");
        Random random = new Random();
        List<Item> items = new ArrayList<>();
        int batchSize = 1000;
        
        for (int i = 1; i <= 100000; i++) {
            Item item = new Item();
            item.setSku(String.format("SKU-%08d", i));
            item.setName("Item " + String.format("%08d", i));
            item.setPrice(BigDecimal.valueOf(10 + random.nextDouble() * 1000).setScale(2, RoundingMode.HALF_UP));
            item.setStock(random.nextInt(1000));
            // Distribute items across categories (~50 per category)
            int categoryIndex = ((i - 1) / 50) % 2000;
            item.setCategory(categories.get(categoryIndex));
            item.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
            items.add(item);
            
            // Batch save
            if (items.size() >= batchSize) {
                itemRepo.saveAll(items);
                logger.info("Saved {} items...", i);
                items.clear();
            }
        }
        
        // Save remaining items
        if (!items.isEmpty()) {
            itemRepo.saveAll(items);
        }
        
        logger.info("Data initialization completed. Created {} items", 100000);
    }
}

