package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.NoteVersion;
import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.repository.NoteRepository;
import com.gerenzhishiku.backend.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;
    private final NoteVersionService noteVersionService;
    
    public List<Note> getAllNotes(User user) {
        return noteRepository.findByUserOrderByIsPinnedDescSortOrderAscCreatedAtDesc(user);
    }
    
    public List<Note> getNotesByTag(User user, Long tagId) {
        Optional<Tag> tagOpt = tagRepository.findById(tagId);
        if (tagOpt.isPresent() && tagOpt.get().getUser().getId().equals(user.getId())) {
            return noteRepository.findByUserAndTagsContainingOrderByIsPinnedDescSortOrderAscCreatedAtDesc(
                user, tagOpt.get());
        }
        return new ArrayList<>();
    }
    
    public List<Note> searchNotes(User user, String keyword, Long tagId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            if (tagId != null) {
                return getNotesByTag(user, tagId);
            }
            return getAllNotes(user);
        }
        if (tagId != null) {
            return noteRepository.searchByTagAndKeyword(user, tagId, keyword.trim());
        }
        return noteRepository.searchByKeyword(user, keyword.trim());
    }
    
    public Optional<Note> getNoteById(User user, Long id) {
        return noteRepository.findByIdAndUser(id, user);
    }
    
    @Transactional
    public Note createNote(User user, Note note, List<Long> tagIds) {
        note.setUser(user);
        note.setSortOrder(0);
        
        if (tagIds != null && !tagIds.isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(tagIds).stream()
                .filter(tag -> tag.getUser().getId().equals(user.getId()))
                .toList();
            note.setTags(tags);
        }
        
        Note savedNote = noteRepository.save(note);
        noteVersionService.saveVersion(savedNote, false);
        
        return savedNote;
    }
    
    @Transactional
    public Optional<Note> updateNote(User user, Long id, Note noteDetails, List<Long> tagIds) {
        return noteRepository.findByIdAndUser(id, user).map(note -> {
            note.setTitle(noteDetails.getTitle());
            note.setContent(noteDetails.getContent());
            note.setIsPinned(noteDetails.getIsPinned() != null ? noteDetails.getIsPinned() : false);
            
            if (tagIds != null) {
                List<Tag> tags = tagRepository.findAllById(tagIds).stream()
                    .filter(tag -> tag.getUser().getId().equals(user.getId()))
                    .toList();
                note.setTags(tags);
            }
            
            Note savedNote = noteRepository.save(note);
            noteVersionService.saveVersion(savedNote, false);
            
            return savedNote;
        });
    }
    
    @Transactional
    public boolean deleteNote(User user, Long id) {
        return noteRepository.findByIdAndUser(id, user).map(note -> {
            noteVersionService.deleteAllVersions(note);
            noteRepository.delete(note);
            return true;
        }).orElse(false);
    }
    
    @Transactional
    public void reorderNotes(User user, List<Long> noteIds) {
        for (int i = 0; i < noteIds.size(); i++) {
            Long noteId = noteIds.get(i);
            final int order = i;
            noteRepository.findByIdAndUser(noteId, user).ifPresent(note -> {
                note.setSortOrder(order);
                noteRepository.save(note);
            });
        }
    }
    
    @Transactional
    public Optional<Note> togglePin(User user, Long id) {
        return noteRepository.findByIdAndUser(id, user).map(note -> {
            note.setIsPinned(!note.getIsPinned());
            return noteRepository.save(note);
        });
    }
    
    @Transactional
    public Note duplicateNote(User user, Long id) {
        Optional<Note> originalOpt = noteRepository.findByIdAndUser(id, user);
        if (originalOpt.isEmpty()) {
            throw new RuntimeException("Note not found");
        }
        
        Note original = originalOpt.get();
        Note duplicate = new Note();
        duplicate.setTitle(original.getTitle() + " (副本)");
        duplicate.setContent(original.getContent());
        duplicate.setIsPinned(false);
        duplicate.setUser(user);
        duplicate.setSortOrder(0);
        duplicate.setTags(new ArrayList<>(original.getTags()));
        
        return noteRepository.save(duplicate);
    }
}
