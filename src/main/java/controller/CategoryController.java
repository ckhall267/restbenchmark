package controller;

import model.Category;
import model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import repository.CategoryRepository;
import repository.ItemRepository;

@RestController
@RequestMapping("/categories")
public class CategoryController {
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired
    private ItemRepository itemRepo;

    @GetMapping
    public Page<Category> getAll(Pageable pageable) {
        return categoryRepo.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Category getOne(@PathVariable Long id) {
        return categoryRepo.findById(id).orElseThrow();
    }

    @GetMapping("/{id}/items")
    public Page<Item> getCategoryItems(@PathVariable Long id, Pageable pageable) {
        return itemRepo.findByCategoryId(id, pageable);
    }

    @PostMapping
    public Category create(@RequestBody Category c) {
        c.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return categoryRepo.save(c);
    }

    @PutMapping("/{id}")
    public Category update(@PathVariable Long id, @RequestBody Category c) {
        Category existing = categoryRepo.findById(id).orElseThrow();
        existing.setCode(c.getCode());
        existing.setName(c.getName());
        existing.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
        return categoryRepo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryRepo.deleteById(id);
    }
}

