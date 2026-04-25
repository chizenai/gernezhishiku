package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.CommentDTO;
import com.gerenzhishiku.backend.dto.CreateCommentRequest;
import com.gerenzhishiku.backend.entity.Comment;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.entity.Visitor;
import com.gerenzhishiku.backend.service.CommentService;
import com.gerenzhishiku.backend.service.UserService;
import com.gerenzhishiku.backend.service.VisitorService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    private final UserService userService;
    private final VisitorService visitorService;
    
    @GetMapping("/blog/{blogId}")
    public ResponseEntity<Page<CommentDTO>> getCommentsByBlog(
        @PathVariable Long blogId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Comment> commentPage = commentService.getCommentsByBlogPage(blogId, pageable);
        return ResponseEntity.ok(commentPage.map(this::toDTO));
    }
    
    @GetMapping("/{id}/replies")
    public ResponseEntity<List<CommentDTO>> getReplies(@PathVariable Long id) {
        List<Comment> replies = commentService.getReplies(id);
        return ResponseEntity.ok(replies.stream().map(this::toDTO).collect(Collectors.toList()));
    }
    
    @PostMapping
    public ResponseEntity<CommentDTO> createComment(
        @RequestBody CreateCommentRequest request,
        HttpServletRequest httpRequest,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        Comment comment;
        
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
            comment = commentService.createUserComment(
                request.getContent(),
                request.getBlogId(),
                request.getParentId(),
                user,
                httpRequest
            );
        } else {
            Visitor currentVisitor = visitorService.getCurrentVisitor(httpRequest).orElse(null);
            
            if (currentVisitor != null) {
                comment = commentService.createComment(
                    request.getContent(),
                    request.getBlogId(),
                    request.getParentId(),
                    currentVisitor,
                    null,
                    httpRequest
                );
            } else {
                comment = commentService.createVisitorComment(
                    request.getContent(),
                    request.getBlogId(),
                    request.getParentId(),
                    request.getNickname(),
                    request.getEmail(),
                    request.getWebsite(),
                    httpRequest
                );
            }
        }
        
        return ResponseEntity.ok(toDTO(comment));
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> likeComment(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        return commentService.incrementLike(id)
            .map(comment -> {
                response.put("success", true);
                response.put("likeCount", comment.getLikeCount());
                return ResponseEntity.ok(response);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteComment(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        Map<String, Boolean> response = new HashMap<>();
        
        if (userDetails == null) {
            response.put("success", false);
            return ResponseEntity.status(401).body(response);
        }
        
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        boolean deleted = commentService.deleteComment(id, user);
        response.put("success", deleted);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/admin/pending")
    public ResponseEntity<Page<CommentDTO>> getPendingComments(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Comment> commentPage = commentService.getPendingComments(pageable);
        return ResponseEntity.ok(commentPage.map(this::toDTO));
    }
    
    @PutMapping("/admin/{id}/approve")
    public ResponseEntity<CommentDTO> approveComment(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        
        return commentService.approveComment(id)
            .map(comment -> ResponseEntity.ok(toDTO(comment)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    private CommentDTO toDTO(Comment comment) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setBlogId(comment.getBlog() != null ? comment.getBlog().getId() : null);
        dto.setParentId(comment.getParent() != null ? comment.getParent().getId() : null);
        dto.setCommenterName(comment.getCommenterName());
        dto.setCommenterAvatar(comment.getCommenterAvatar());
        dto.setIsVisitor(comment.getVisitor() != null);
        dto.setIsApproved(comment.getIsApproved());
        dto.setLikeCount(comment.getLikeCount());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            dto.setReplies(comment.getReplies().stream()
                .map(this::toDTO)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
}
