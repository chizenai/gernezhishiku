package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.*;
import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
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
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {
    
    private final TagService tagService;
    private final UserService userService;
    
    @GetMapping
    public ResponseEntity<List<TagDTO>> getAllTags(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        List<Tag> tags = tagService.getAllTags(user);
        return ResponseEntity.ok(tags.stream().map(this::toDTO).collect(Collectors.toList()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TagDTO> getTagById(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        return tagService.getTagById(user, id)
            .map(tag -> ResponseEntity.ok(toDTO(tag)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<TagDTO> createTag(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestBody CreateTagRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Tag tag = new Tag();
        tag.setName(request.getName());
        tag.setColor(request.getColor() != null ? request.getColor() : "#409EFF");
        
        Tag createdTag = tagService.createTag(user, tag);
        return ResponseEntity.ok(toDTO(createdTag));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TagDTO> updateTag(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id,
        @RequestBody UpdateTagRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Tag tagDetails = new Tag();
        tagDetails.setName(request.getName());
        tagDetails.setColor(request.getColor());
        
        return tagService.updateTag(user, id, tagDetails)
            .map(tag -> ResponseEntity.ok(toDTO(tag)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteTag(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        boolean deleted = tagService.deleteTag(user, id);
        Map<String, Boolean> response = new HashMap<>();
        response.put("success", deleted);
        return ResponseEntity.ok(response);
    }
    
    private TagDTO toDTO(Tag tag) {
        TagDTO dto = new TagDTO();
        dto.setId(tag.getId());
        dto.setName(tag.getName());
        dto.setColor(tag.getColor());
        return dto;
    }
}
