package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Blog;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.repository.BlogRepository;
import com.gerenzhishiku.backend.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final CommentRepository commentRepository;
    
    public Page<Blog> getAllPublishedBlogs(Pageable pageable) {
        return blogRepository.findByIsPublishedTrueOrderByCreatedAtDesc(pageable);
    }
    
    public Page<Blog> getPublishedBlogsByCategory(String category, Pageable pageable) {
        return blogRepository.findByIsPublishedTrueAndCategoryOrderByCreatedAtDesc(category, pageable);
    }
    
    public Page<Blog> searchPublishedBlogs(String keyword, Pageable pageable) {
        return blogRepository.searchPublished(keyword, pageable);
    }
    
    public Optional<Blog> getPublishedBlogById(Long id) {
        Optional<Blog> blogOpt = blogRepository.findByIdAndIsPublishedTrue(id);
        blogOpt.ifPresent(blog -> {
            blog.setViewCount(blog.getViewCount() + 1);
            blogRepository.save(blog);
        });
        return blogOpt;
    }
    
    public List<String> getAllCategories() {
        return blogRepository.findAllPublishedCategories();
    }
    
    public List<Blog> getPopularBlogs(int limit) {
        return blogRepository.findTop5ByOrderByViewCountDesc(
            org.springframework.data.domain.PageRequest.of(0, limit)
        );
    }
    
    public Page<Blog> getBlogsByAuthor(User author, Pageable pageable) {
        return blogRepository.findByAuthor(author, pageable);
    }
    
    public Optional<Blog> getBlogByIdAndAuthor(User author, Long id) {
        return blogRepository.findById(id)
            .filter(blog -> blog.getAuthor().getId().equals(author.getId()));
    }
    
    @Transactional
    public Blog createBlog(User author, Blog blog) {
        blog.setAuthor(author);
        if (blog.getIsPublished() == null) {
            blog.setIsPublished(false);
        }
        if (blog.getViewCount() == null) {
            blog.setViewCount(0);
        }
        if (blog.getLikeCount() == null) {
            blog.setLikeCount(0);
        }
        if (Boolean.TRUE.equals(blog.getIsPublished())) {
            blog.setPublishedAt(LocalDateTime.now());
        }
        return blogRepository.save(blog);
    }
    
    @Transactional
    public Optional<Blog> updateBlog(User author, Long id, Blog blogDetails) {
        return blogRepository.findById(id)
            .filter(blog -> blog.getAuthor().getId().equals(author.getId()))
            .map(blog -> {
                if (blogDetails.getTitle() != null) {
                    blog.setTitle(blogDetails.getTitle());
                }
                if (blogDetails.getContent() != null) {
                    blog.setContent(blogDetails.getContent());
                }
                if (blogDetails.getSummary() != null) {
                    blog.setSummary(blogDetails.getSummary());
                }
                if (blogDetails.getCoverImage() != null) {
                    blog.setCoverImage(blogDetails.getCoverImage());
                }
                if (blogDetails.getCategory() != null) {
                    blog.setCategory(blogDetails.getCategory());
                }
                if (blogDetails.getIsPublished() != null && !blogDetails.getIsPublished().equals(blog.getIsPublished())) {
                    blog.setIsPublished(blogDetails.getIsPublished());
                    if (Boolean.TRUE.equals(blogDetails.getIsPublished()) && blog.getPublishedAt() == null) {
                        blog.setPublishedAt(LocalDateTime.now());
                    }
                }
                return blogRepository.save(blog);
            });
    }
    
    @Transactional
    public boolean deleteBlog(User author, Long id) {
        return blogRepository.findById(id)
            .filter(blog -> blog.getAuthor().getId().equals(author.getId()))
            .map(blog -> {
                blogRepository.delete(blog);
                return true;
            })
            .orElse(false);
    }
    
    @Transactional
    public Optional<Blog> togglePublish(User author, Long id) {
        return blogRepository.findById(id)
            .filter(blog -> blog.getAuthor().getId().equals(author.getId()))
            .map(blog -> {
                blog.setIsPublished(!blog.getIsPublished());
                if (Boolean.TRUE.equals(blog.getIsPublished()) && blog.getPublishedAt() == null) {
                    blog.setPublishedAt(LocalDateTime.now());
                }
                return blogRepository.save(blog);
            });
    }
    
    @Transactional
    public Optional<Blog> incrementLike(Long id) {
        return blogRepository.findByIdAndIsPublishedTrue(id).map(blog -> {
            blog.setLikeCount(blog.getLikeCount() + 1);
            return blogRepository.save(blog);
        });
    }
    
    public long getPublishedCount() {
        return blogRepository.countPublished();
    }
}
