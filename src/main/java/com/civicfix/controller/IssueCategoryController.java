package com.civicfix.controller;

import com.civicfix.dto.IssueCategoryDTO;
import com.civicfix.service.IssueCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IssueCategoryController {
    
    private final IssueCategoryService categoryService;
    
    @PostMapping
    public ResponseEntity<IssueCategoryDTO> createCategory(@Valid @RequestBody IssueCategoryDTO dto) {
        IssueCategoryDTO created = categoryService.createCategory(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<IssueCategoryDTO>> getAllCategories(
            @RequestParam(required = false) Long departmentId) {
        List<IssueCategoryDTO> categories = departmentId != null
                ? categoryService.getCategoriesByDepartment(departmentId)
                : categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<IssueCategoryDTO> getCategoryById(@PathVariable Long id) {
        IssueCategoryDTO category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(category);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<IssueCategoryDTO> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody IssueCategoryDTO dto) {
        IssueCategoryDTO updated = categoryService.updateCategory(id, dto);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
