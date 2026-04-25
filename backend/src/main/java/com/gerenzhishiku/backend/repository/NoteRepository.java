package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUserOrderByIsPinnedDescSortOrderAscCreatedAtDesc(User user);
    
    Optional<Note> findByIdAndUser(Long id, User user);
    
    List<Note> findByUserAndTagsContainingOrderByIsPinnedDescSortOrderAscCreatedAtDesc(User user, Tag tag);
    
    @Query("SELECT n FROM Note n WHERE n.user = :user AND " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY n.isPinned DESC, n.sortOrder ASC, n.createdAt DESC")
    List<Note> searchByKeyword(@Param("user") User user, @Param("keyword") String keyword);
    
    @Query("SELECT n FROM Note n JOIN n.tags t WHERE n.user = :user AND " +
           "t.id = :tagId AND " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY n.isPinned DESC, n.sortOrder ASC, n.createdAt DESC")
    List<Note> searchByTagAndKeyword(@Param("user") User user, 
                                       @Param("tagId") Long tagId, 
                                       @Param("keyword") String keyword);
}
