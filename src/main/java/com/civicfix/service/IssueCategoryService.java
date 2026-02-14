package com.civicfix.service;

import com.civicfix.dto.IssueCategoryDTO;
import com.civicfix.entity.Department;
import com.civicfix.entity.IssueCategory;
import com.civicfix.exception.ResourceNotFoundException;
import com.civicfix.repository.DepartmentRepository;
import com.civicfix.repository.IssueCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueCategoryService {
    
    private final IssueCategoryRepository issueCategoryRepository;
    private final DepartmentRepository departmentRepository;
    
    @Transactional
    public IssueCategoryDTO createCategory(IssueCategoryDTO dto) {
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));
        
        IssueCategory category = new IssueCategory();
        category.setName(dto.getName());
        category.setDepartment(department);
        category.setSlaHours(dto.getSlaHours());
        category.setIcon(dto.getIcon());
        category.setColor(dto.getColor());
        
        IssueCategory saved = issueCategoryRepository.save(category);
        return convertToDTO(saved);
    }
    
    public List<IssueCategoryDTO> getAllCategories() {
        return issueCategoryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IssueCategoryDTO> getCategoriesByDepartment(Long departmentId) {
        return issueCategoryRepository.findByDepartmentId(departmentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public IssueCategoryDTO getCategoryById(Long id) {
        IssueCategory category = issueCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return convertToDTO(category);
    }
    
    @Transactional
    public IssueCategoryDTO updateCategory(Long id, IssueCategoryDTO dto) {
        IssueCategory category = issueCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        
        if (dto.getName() != null) {
            category.setName(dto.getName());
        }
        if (dto.getSlaHours() != null) {
            category.setSlaHours(dto.getSlaHours());
        }
        if (dto.getIcon() != null) {
            category.setIcon(dto.getIcon());
        }
        if (dto.getColor() != null) {
            category.setColor(dto.getColor());
        }
        
        IssueCategory updated = issueCategoryRepository.save(category);
        return convertToDTO(updated);
    }
    
    @Transactional
    public void deleteCategory(Long id) {
        if (!issueCategoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        issueCategoryRepository.deleteById(id);
    }
    
    private IssueCategoryDTO convertToDTO(IssueCategory category) {
        IssueCategoryDTO dto = new IssueCategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDepartmentId(category.getDepartment().getId());
        dto.setDepartmentName(category.getDepartment().getName());
        dto.setSlaHours(category.getSlaHours());
        dto.setIcon(category.getIcon());
        dto.setColor(category.getColor());
        return dto;
    }
}
