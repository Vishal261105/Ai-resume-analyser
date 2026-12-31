package com.example.ai_resume_analyzer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JobListingRepository extends JpaRepository<JobListing, Long> {

    @Query("SELECT j FROM JobListing j WHERE " +
           "(:city IS NULL OR :city = '' OR LOWER(j.city) = LOWER(:city)) AND " +
           "(:area IS NULL OR :area = '' OR LOWER(j.area) = LOWER(:area)) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.company) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<JobListing> searchJobs(@Param("city") String city,
                                @Param("area") String area,
                                @Param("keyword") String keyword);
}
