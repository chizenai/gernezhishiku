package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Comment;
import com.gerenzhishiku.backend.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByBlogAndParentIsNullOrderByCreatedAtDesc(Blog blog);
    
    Page<Comment> findByBlogAndParentIsNullAndIsApprovedTrueOrderByCreatedAtDesc(Blog blog, Pageable pageable);
    
    List<Comment> findByParentOrderByCreatedAtAsc(Comment parent);
    
    @Query("SELECT c FROM Comment c WHERE c.blog.id = :blogId AND c.parent IS NULL AND c.isApproved = true ORDER BY c.createdAt DESC")
    List<Comment> findRootCommentsByBlogId(@Param("blogId") Long blogId);
    
    @Query("SELECT c FROM Comment c WHERE c.parent.id = :parentId AND c.isApproved = true ORDER BY c.createdAt ASC")
    List<Comment> findRepliesByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.blog.id = :blogId AND c.isApproved = true")
    long countApprovedByBlogId(@Param("blogId") Long blogId);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.isApproved = false")
    long countPendingApproval();
    
    Page<Comment> findByIsApprovedFalseOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Comment> findByIsApprovedTrueOrderByCreatedAtDesc(Pageable pageable);
}
