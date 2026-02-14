package com.civicfix.repository;

import com.civicfix.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByCitizenId(Long citizenId);
    List<Issue> findByStatus(Issue.IssueStatus status);
    List<Issue> findByAssignedOfficerId(Long officerId);
    List<Issue> findByLocationZoneId(Long zoneId);
    List<Issue> findByCategoryDepartmentId(Long departmentId);
    
    @Query("SELECT i FROM Issue i WHERE i.locationZone.id = :zoneId AND i.category.department.id = :departmentId")
    List<Issue> findByZoneAndDepartment(@Param("zoneId") Long zoneId, @Param("departmentId") Long departmentId);
    
    @Query("SELECT i FROM Issue i WHERE i.slaBreach = true")
    List<Issue> findSlaBreachedIssues();
    
    // For nearby issues - simplified version without actual geographic calculation
    @Query("SELECT i FROM Issue i WHERE " +
           "i.latitude BETWEEN :minLat AND :maxLat AND " +
           "i.longitude BETWEEN :minLng AND :maxLng")
    List<Issue> findNearbyIssues(
        @Param("minLat") Double minLat,
        @Param("maxLat") Double maxLat,
        @Param("minLng") Double minLng,
        @Param("maxLng") Double maxLng
    );
}
