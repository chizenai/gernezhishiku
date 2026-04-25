package com.gerenzhishiku.backend.repository;

import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.NoteVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteVersionRepository extends JpaRepository<NoteVersion, Long> {
    
    List<NoteVersion> findByNoteOrderByVersionNumberDesc(Note note);
    
    List<NoteVersion> findByNoteOrderByCreatedAtDesc(Note note);
    
    @Query("SELECT nv FROM NoteVersion nv WHERE nv.note = :note ORDER BY nv.versionNumber DESC")
    List<NoteVersion> findLatestVersions(@Param("note") Note note);
    
    @Query("SELECT MAX(nv.versionNumber) FROM NoteVersion nv WHERE nv.note = :note")
    Optional<Integer> findMaxVersionNumber(@Param("note") Note note);
    
    @Query("SELECT nv FROM NoteVersion nv WHERE nv.note = :note AND nv.isDraft = true ORDER BY nv.createdAt DESC")
    List<NoteVersion> findDraftsByNote(@Param("note") Note note);
    
    void deleteByNote(Note note);
    
    long countByNote(Note note);
}
