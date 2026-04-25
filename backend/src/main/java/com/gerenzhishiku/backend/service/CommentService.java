package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Blog;
import com.gerenzhishiku.backend.entity.Comment;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.entity.Visitor;
import com.gerenzhishiku.backend.repository.BlogRepository;
import com.gerenzhishiku.backend.repository.CommentRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final BlogRepository blogRepository;
    private final VisitorService visitorService;
    
    public List<Comment> getCommentsByBlog(Long blogId) {
        return commentRepository.findRootCommentsByBlogId(blogId);
    }
    
    public Page<Comment> getCommentsByBlogPage(Long blogId, Pageable pageable) {
        Optional<Blog> blogOpt = blogRepository.findById(blogId);
        if (blogOpt.isPresent()) {
            return commentRepository.findByBlogAndParentIsNullAndIsApprovedTrueOrderByCreatedAtDesc(
                blogOpt.get(), pageable);
        }
        return Page.empty();
    }
    
    public List<Comment> getReplies(Long parentId) {
        return commentRepository.findRepliesByParentId(parentId);
    }
    
    @Transactional
    public Comment createComment(
        String content,
        Long blogId,
        Long parentId,
        Visitor visitor,
        User user,
        HttpServletRequest request
    ) {
        Optional<Blog> blogOpt = blogRepository.findById(blogId);
        if (blogOpt.isEmpty()) {
            throw new RuntimeException("Blog not found");
        }
        
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setBlog(blogOpt.get());
        comment.setIsApproved(true);
        comment.setLikeCount(0);
        
        if (request != null) {
            comment.setIpAddress(getClientIp(request));
            comment.setUserAgent(request.getHeader("User-Agent"));
        }
        
        if (parentId != null) {
            commentRepository.findById(parentId).ifPresent(comment::setParent);
        }
        
        if (visitor != null) {
            comment.setVisitor(visitor);
        }
        
        if (user != null) {
            comment.setUser(user);
        }
        
        return commentRepository.save(comment);
    }
    
    @Transactional
    public Comment createVisitorComment(
        String content,
        Long blogId,
        Long parentId,
        String nickname,
        String email,
        String website,
        HttpServletRequest request
    ) {
        Visitor visitor = visitorService.getOrCreateVisitor(nickname, email, website, request);
        return createComment(content, blogId, parentId, visitor, null, request);
    }
    
    @Transactional
    public Comment createUserComment(
        String content,
        Long blogId,
        Long parentId,
        User user,
        HttpServletRequest request
    ) {
        return createComment(content, blogId, parentId, null, user, request);
    }
    
    @Transactional
    public boolean deleteComment(Long id, User user) {
        Optional<Comment> commentOpt = commentRepository.findById(id);
        if (commentOpt.isEmpty()) {
            return false;
        }
        
        Comment comment = commentOpt.get();
        boolean isOwner = comment.getUser() != null && comment.getUser().getId().equals(user.getId());
        boolean isBlogAuthor = comment.getBlog().getAuthor().getId().equals(user.getId());
        
        if (isOwner || isBlogAuthor) {
            commentRepository.delete(comment);
            return true;
        }
        return false;
    }
    
    @Transactional
    public Optional<Comment> approveComment(Long id) {
        return commentRepository.findById(id).map(comment -> {
            comment.setIsApproved(true);
            return commentRepository.save(comment);
        });
    }
    
    @Transactional
    public Optional<Comment> incrementLike(Long id) {
        return commentRepository.findById(id).map(comment -> {
            comment.setLikeCount(comment.getLikeCount() + 1);
            return commentRepository.save(comment);
        });
    }
    
    public long getCommentCountByBlog(Long blogId) {
        return commentRepository.countApprovedByBlogId(blogId);
    }
    
    public Page<Comment> getPendingComments(Pageable pageable) {
        return commentRepository.findByIsApprovedFalseOrderByCreatedAtDesc(pageable);
    }
    
    public Page<Comment> getAllComments(Pageable pageable) {
        return commentRepository.findByIsApprovedTrueOrderByCreatedAtDesc(pageable);
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
