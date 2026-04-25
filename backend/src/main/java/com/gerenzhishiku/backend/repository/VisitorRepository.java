package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    
    Optional<Visitor> findByNickname(String nickname);
    
    Optional<Visitor> findByEmail(String email);
    
    Optional<Visitor> findBySessionId(String sessionId);
    
    boolean existsByNickname(String nickname);
    
    boolean existsByEmail(String email);
    
    Optional<Visitor> findByNicknameAndPassword(String nickname, String password);
}
