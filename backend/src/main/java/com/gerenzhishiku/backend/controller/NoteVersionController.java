package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.NoteDTO;
import com.gerenzhishiku.backend.dto.NoteVersionDTO;
import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.NoteVersion;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.service.NoteService;
import com.gerenzhishiku.backend.service.NoteVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes/{noteId}/versions")
@RequiredArgsConstructor
public class NoteVersionController {
    private final NoteVersionService noteVersionService;
    private final NoteService noteService;
    
    @GetMapping
    public ResponseEntity<List<NoteVersionDTO>> getVersions(
            @AuthenticationPrincipal User user,
            @PathVariable Long noteId) {
        
        Optional<Note> noteOpt = noteService.getNoteById(user, noteId);
        
        if (noteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        List<NoteVersion> versions = noteVersionService.getVersionsByNote(noteOpt.get());
        List<NoteVersionDTO> versionDTOs = versions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(versionDTOs);
    }
    
    @GetMapping("/{versionId}")
    public ResponseEntity<NoteVersionDTO> getVersion(
            @AuthenticationPrincipal User user,
            @PathVariable Long noteId,
            @PathVariable Long versionId) {
        
        Optional<Note> noteOpt = noteService.getNoteById(user, noteId);
        
        if (noteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Optional<NoteVersion> versionOpt = noteVersionService.getVersionById(versionId);
        
        if (versionOpt.isEmpty() || !versionOpt.get().getNote().getId().equals(noteId)) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(convertToDTO(versionOpt.get()));
    }
    
    @PostMapping("/{versionId}/restore")
    public ResponseEntity<NoteDTO> restoreVersion(
            @AuthenticationPrincipal User user,
            @PathVariable Long noteId,
            @PathVariable Long versionId) {
        
        Optional<Note> noteOpt = noteService.getNoteById(user, noteId);
        
        if (noteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        try {
            Note restoredNote = noteVersionService.restoreVersion(noteOpt.get(), versionId);
            return ResponseEntity.ok(convertToNoteDTO(restoredNote));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/draft")
    public ResponseEntity<NoteVersionDTO> saveDraft(
            @AuthenticationPrincipal User user,
            @PathVariable Long noteId,
            @RequestBody NoteVersionDTO draftDTO) {
        
        Optional<Note> noteOpt = noteService.getNoteById(user, noteId);
        
        if (noteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Note note = noteOpt.get();
        
        if (draftDTO.getTitle() != null) {
            note.setTitle(draftDTO.getTitle());
        }
        if (draftDTO.getContent() != null) {
            note.setContent(draftDTO.getContent());
        }
        
        NoteVersion draftVersion = noteVersionService.saveVersion(note, true);
        
        return ResponseEntity.ok(convertToDTO(draftVersion));
    }
    
    @GetMapping("/draft/latest")
    public ResponseEntity<NoteVersionDTO> getLatestDraft(
            @AuthenticationPrincipal User user,
            @PathVariable Long noteId) {
        
        Optional<Note> noteOpt = noteService.getNoteById(user, noteId);
        
        if (noteOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Optional<NoteVersion> draftOpt = noteVersionService.getLatestDraft(noteOpt.get());
        
        if (draftOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(convertToDTO(draftOpt.get()));
    }
    
    private NoteVersionDTO convertToDTO(NoteVersion version) {
        NoteVersionDTO dto = new NoteVersionDTO();
        dto.setId(version.getId());
        dto.setTitle(version.getTitle());
        dto.setContent(version.getContent());
        dto.setVersionNumber(version.getVersionNumber());
        dto.setIsDraft(version.getIsDraft());
        dto.setCreatedAt(version.getCreatedAt());
        return dto;
    }
    
    private NoteDTO convertToNoteDTO(Note note) {
        NoteDTO dto = new NoteDTO();
        dto.setId(note.getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setIsPinned(note.getIsPinned());
        dto.setSortOrder(note.getSortOrder());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());
        if (note.getTags() != null) {
            dto.setTagIds(note.getTags().stream().map(tag -> tag.getId()).collect(Collectors.toList()));
        }
        return dto;
    }
}
