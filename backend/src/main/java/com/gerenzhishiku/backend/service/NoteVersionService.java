package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.NoteVersion;
import com.gerenzhishiku.backend.repository.NoteRepository;
import com.gerenzhishiku.backend.repository.NoteVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NoteVersionService {
    private final NoteVersionRepository noteVersionRepository;
    private final NoteRepository noteRepository;
    
    private static final int MAX_VERSIONS = 10;
    
    @Transactional
    public NoteVersion saveVersion(Note note, boolean isDraft) {
        Integer maxVersion = noteVersionRepository.findMaxVersionNumber(note).orElse(0);
        int newVersion = maxVersion + 1;
        
        NoteVersion version = new NoteVersion();
        version.setNote(note);
        version.setTitle(note.getTitle());
        version.setContent(note.getContent());
        version.setVersionNumber(newVersion);
        version.setIsDraft(isDraft);
        
        NoteVersion savedVersion = noteVersionRepository.save(version);
        
        cleanupOldVersions(note);
        
        return savedVersion;
    }
    
    @Transactional
    public void cleanupOldVersions(Note note) {
        List<NoteVersion> versions = noteVersionRepository.findByNoteOrderByCreatedAtDesc(note);
        
        if (versions.size() > MAX_VERSIONS) {
            List<NoteVersion> versionsToDelete = versions.subList(MAX_VERSIONS, versions.size());
            noteVersionRepository.deleteAll(versionsToDelete);
        }
    }
    
    public List<NoteVersion> getVersionsByNote(Note note) {
        return noteVersionRepository.findByNoteOrderByVersionNumberDesc(note);
    }
    
    public Optional<NoteVersion> getVersionById(Long id) {
        return noteVersionRepository.findById(id);
    }
    
    @Transactional
    public Note restoreVersion(Note note, Long versionId) {
        Optional<NoteVersion> versionOpt = noteVersionRepository.findById(versionId);
        
        if (versionOpt.isEmpty()) {
            throw new RuntimeException("Version not found");
        }
        
        NoteVersion version = versionOpt.get();
        
        if (!version.getNote().getId().equals(note.getId())) {
            throw new RuntimeException("Version does not belong to this note");
        }
        
        note.setTitle(version.getTitle());
        note.setContent(version.getContent());
        
        Note savedNote = noteRepository.save(note);
        
        saveVersion(savedNote, false);
        
        return savedNote;
    }
    
    public Optional<NoteVersion> getLatestDraft(Note note) {
        List<NoteVersion> drafts = noteVersionRepository.findDraftsByNote(note);
        return drafts.isEmpty() ? Optional.empty() : Optional.of(drafts.get(0));
    }
    
    @Transactional
    public void deleteAllVersions(Note note) {
        noteVersionRepository.deleteByNote(note);
    }
    
    public long getVersionCount(Note note) {
        return noteVersionRepository.countByNote(note);
    }
}
