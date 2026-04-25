package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.*;
import com.gerenzhishiku.backend.entity.Note;
import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.service.NoteService;
import com.gerenzhishiku.backend.service.TagService;
import com.gerenzhishiku.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {
    
    private final NoteService noteService;
    private final UserService userService;
    
    @GetMapping
    public ResponseEntity<List<NoteDTO>> getAllNotes(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Long tagId
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        List<Note> notes = noteService.searchNotes(user, keyword, tagId);
        return ResponseEntity.ok(notes.stream().map(this::toDTO).collect(Collectors.toList()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<NoteDTO> getNoteById(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        return noteService.getNoteById(user, id)
            .map(note -> ResponseEntity.ok(toDTO(note)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<NoteDTO> createNote(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestBody CreateNoteRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setIsPinned(request.getIsPinned() != null ? request.getIsPinned() : false);
        
        Note createdNote = noteService.createNote(user, note, request.getTagIds());
        return ResponseEntity.ok(toDTO(createdNote));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<NoteDTO> updateNote(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id,
        @RequestBody UpdateNoteRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Note noteDetails = new Note();
        noteDetails.setTitle(request.getTitle());
        noteDetails.setContent(request.getContent());
        noteDetails.setIsPinned(request.getIsPinned());
        
        return noteService.updateNote(user, id, noteDetails, request.getTagIds())
            .map(note -> ResponseEntity.ok(toDTO(note)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteNote(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        boolean deleted = noteService.deleteNote(user, id);
        Map<String, Boolean> response = new HashMap<>();
        response.put("success", deleted);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/pin")
    public ResponseEntity<NoteDTO> togglePin(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        return noteService.togglePin(user, id)
            .map(note -> ResponseEntity.ok(toDTO(note)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<NoteDTO> duplicateNote(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Note duplicated = noteService.duplicateNote(user, id);
        return ResponseEntity.ok(toDTO(duplicated));
    }
    
    @PostMapping("/reorder")
    public ResponseEntity<Map<String, Boolean>> reorderNotes(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestBody ReorderRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        noteService.reorderNotes(user, request.getNoteIds());
        Map<String, Boolean> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
    
    private NoteDTO toDTO(Note note) {
        NoteDTO dto = new NoteDTO();
        dto.setId(note.getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setIsPinned(note.getIsPinned());
        dto.setCreatedAt(note.getCreatedAt());
        dto.setUpdatedAt(note.getUpdatedAt());
        dto.setTags(note.getTags().stream().map(tag -> {
            TagDTO tagDTO = new TagDTO();
            tagDTO.setId(tag.getId());
            tagDTO.setName(tag.getName());
            tagDTO.setColor(tag.getColor());
            return tagDTO;
        }).collect(Collectors.toList()));
        return dto;
    }
}
