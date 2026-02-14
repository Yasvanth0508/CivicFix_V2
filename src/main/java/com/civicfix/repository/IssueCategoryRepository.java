package com.civicfix.repository;

import com.civicfix.entity.IssueCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueCategoryRepository extends JpaRepository<IssueCategory, Long> {
    List<IssueCategory> findByDepartmentId(Long departmentId);
}
