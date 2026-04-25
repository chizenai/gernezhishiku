package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByUserOrderByCreatedAtDesc(User user);
    Optional<Tag> findByIdAndUser(Long id, User user);
    boolean existsByNameAndUser(String name, User user);
}
