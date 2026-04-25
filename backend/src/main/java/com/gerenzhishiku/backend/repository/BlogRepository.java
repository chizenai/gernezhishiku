package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Blog;
import com.gerenzhishiku.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    
    Page<Blog> findByIsPublishedTrueOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Blog> findByIsPublishedTrueAndCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    
    Optional<Blog> findByIdAndIsPublishedTrue(Long id);
    
    List<Blog> findByAuthorOrderByCreatedAtDesc(User author);
    
    Page<Blog> findByAuthor(User author, Pageable pageable);
    
    @Query("SELECT b FROM Blog b WHERE b.isPublished = true AND " +
           "(LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(b.summary) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY b.createdAt DESC")
    Page<Blog> searchPublished(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT DISTINCT b.category FROM Blog b WHERE b.isPublished = true AND b.category IS NOT NULL")
    List<String> findAllPublishedCategories();
    
    @Query("SELECT COUNT(b) FROM Blog b WHERE b.isPublished = true")
    long countPublished();
    
    @Query("SELECT b FROM Blog b WHERE b.isPublished = true ORDER BY b.viewCount DESC")
    List<Blog> findTop5ByOrderByViewCountDesc(Pageable pageable);
}
