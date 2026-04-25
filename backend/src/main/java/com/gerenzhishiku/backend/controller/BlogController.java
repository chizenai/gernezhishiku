package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.*;
import com.gerenzhishiku.backend.entity.Blog;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.service.BlogService;
import com.gerenzhishiku.backend.service.CommentService;
import com.gerenzhishiku.backend.service.UserService;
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
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {
    
    private final BlogService blogService;
    private final CommentService commentService;
    private final UserService userService;
    
    @GetMapping
    public ResponseEntity<Page<BlogDTO>> getAllPublishedBlogs(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String keyword
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Blog> blogPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            blogPage = blogService.searchPublishedBlogs(keyword.trim(), pageable);
        } else if (category != null && !category.trim().isEmpty()) {
            blogPage = blogService.getPublishedBlogsByCategory(category.trim(), pageable);
        } else {
            blogPage = blogService.getAllPublishedBlogs(pageable);
        }
        
        return ResponseEntity.ok(blogPage.map(this::toDTO));
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(blogService.getAllCategories());
    }
    
    @GetMapping("/popular")
    public ResponseEntity<List<BlogDTO>> getPopularBlogs(
        @RequestParam(defaultValue = "5") int limit
    ) {
        List<Blog> blogs = blogService.getPopularBlogs(limit);
        return ResponseEntity.ok(blogs.stream().map(this::toDTO).collect(Collectors.toList()));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BlogDTO> getBlogById(@PathVariable Long id) {
        return blogService.getPublishedBlogById(id)
            .map(blog -> ResponseEntity.ok(toDTO(blog)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> likeBlog(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        return blogService.incrementLike(id)
            .map(blog -> {
                response.put("success", true);
                response.put("likeCount", blog.getLikeCount());
                return ResponseEntity.ok(response);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/admin")
    public ResponseEntity<Page<BlogDTO>> getMyBlogs(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Blog> blogPage = blogService.getBlogsByAuthor(user, pageable);
        return ResponseEntity.ok(blogPage.map(this::toDTO));
    }
    
    @PostMapping("/admin")
    public ResponseEntity<BlogDTO> createBlog(
        @AuthenticationPrincipal UserDetails userDetails,
        @RequestBody CreateBlogRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setSummary(request.getSummary());
        blog.setCoverImage(request.getCoverImage());
        blog.setIsPublished(request.getIsPublished() != null ? request.getIsPublished() : false);
        blog.setCategory(request.getCategory());
        
        Blog createdBlog = blogService.createBlog(user, blog);
        return ResponseEntity.ok(toDTO(createdBlog));
    }
    
    @PutMapping("/admin/{id}")
    public ResponseEntity<BlogDTO> updateBlog(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id,
        @RequestBody UpdateBlogRequest request
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        
        Blog blogDetails = new Blog();
        blogDetails.setTitle(request.getTitle());
        blogDetails.setContent(request.getContent());
        blogDetails.setSummary(request.getSummary());
        blogDetails.setCoverImage(request.getCoverImage());
        blogDetails.setIsPublished(request.getIsPublished());
        blogDetails.setCategory(request.getCategory());
        
        return blogService.updateBlog(user, id, blogDetails)
            .map(blog -> ResponseEntity.ok(toDTO(blog)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteBlog(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        boolean deleted = blogService.deleteBlog(user, id);
        Map<String, Boolean> response = new HashMap<>();
        response.put("success", deleted);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/admin/{id}/publish")
    public ResponseEntity<BlogDTO> togglePublish(
        @AuthenticationPrincipal UserDetails userDetails,
        @PathVariable Long id
    ) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        return blogService.togglePublish(user, id)
            .map(blog -> ResponseEntity.ok(toDTO(blog)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    private BlogDTO toDTO(Blog blog) {
        BlogDTO dto = new BlogDTO();
        dto.setId(blog.getId());
        dto.setTitle(blog.getTitle());
        dto.setContent(blog.getContent());
        dto.setSummary(blog.getSummary());
        dto.setCoverImage(blog.getCoverImage());
        dto.setIsPublished(blog.getIsPublished());
        dto.setViewCount(blog.getViewCount());
        dto.setLikeCount(blog.getLikeCount());
        dto.setCategory(blog.getCategory());
        dto.setCreatedAt(blog.getCreatedAt());
        dto.setUpdatedAt(blog.getUpdatedAt());
        dto.setPublishedAt(blog.getPublishedAt());
        dto.setCommentCount(commentService.getCommentCountByBlog(blog.getId()));
        
        if (blog.getAuthor() != null) {
            UserDTO authorDTO = new UserDTO();
            authorDTO.setId(blog.getAuthor().getId());
            authorDTO.setUsername(blog.getAuthor().getUsername());
            dto.setAuthor(authorDTO);
        }
        
        return dto;
    }
}
