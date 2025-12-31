package controller;

import model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import repository.ItemRepository;
import repository.CategoryRepository;

@RestController
@RequestMapping("/items")
public class ItemController {
    @Autowired
    private ItemRepository itemRepo;
    
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired(required = false)
    private org.springframework.core.env.Environment env;

    @GetMapping
    public Page<Item> getAll(
            @RequestParam(required = false) Long categoryId,
            Pageable pageable) {
        if (categoryId != null) {
            // Check if JOIN FETCH mode is enabled
            boolean useJoinFetch = env != null && 
                "true".equalsIgnoreCase(env.getProperty("USE_JOIN_FETCH", "false"));
            
            if (useJoinFetch) {
                return itemRepo.findByCategoryIdWithJoinFetch(categoryId, pageable);
            } else {
                return itemRepo.findByCategoryId(categoryId, pageable);
            }
        }
        return itemRepo.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Item getOne(@PathVariable Long id) {
        return itemRepo.findById(id).orElseThrow();
    }

    @PostMapping
    public Item create(@RequestBody Item item) {
        // Ensure category is loaded if provided
        if (item.getCategory() != null && item.getCategory().getId() != null) {
            item.setCategory(categoryRepo.findById(item.getCategory().getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found")));
        }
        item.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return itemRepo.save(item);
    }

    @PutMapping("/{id}")
    public Item update(@PathVariable Long id, @RequestBody Item item) {
        Item existing = itemRepo.findById(id).orElseThrow();
        existing.setSku(item.getSku());
        existing.setName(item.getName());
        existing.setPrice(item.getPrice());
        existing.setStock(item.getStock());
        existing.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        if (item.getCategory() != null && item.getCategory().getId() != null) {
            existing.setCategory(categoryRepo.findById(item.getCategory().getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found")));
        }
        return itemRepo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        itemRepo.deleteById(id);
    }
}

