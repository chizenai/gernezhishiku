package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Tag;
import com.gerenzhishiku.backend.entity.User;
import com.gerenzhishiku.backend.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;
    
    public List<Tag> getAllTags(User user) {
        return tagRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Optional<Tag> getTagById(User user, Long id) {
        return tagRepository.findByIdAndUser(id, user);
    }
    
    @Transactional
    public Tag createTag(User user, Tag tag) {
        if (tagRepository.existsByNameAndUser(tag.getName(), user)) {
            throw new RuntimeException("Tag name already exists");
        }
        tag.setUser(user);
        return tagRepository.save(tag);
    }
    
    @Transactional
    public Optional<Tag> updateTag(User user, Long id, Tag tagDetails) {
        return tagRepository.findByIdAndUser(id, user).map(tag -> {
            if (!tag.getName().equals(tagDetails.getName()) &&
                tagRepository.existsByNameAndUser(tagDetails.getName(), user)) {
                throw new RuntimeException("Tag name already exists");
            }
            tag.setName(tagDetails.getName());
            tag.setColor(tagDetails.getColor());
            return tagRepository.save(tag);
        });
    }
    
    @Transactional
    public boolean deleteTag(User user, Long id) {
        return tagRepository.findByIdAndUser(id, user).map(tag -> {
            tagRepository.delete(tag);
            return true;
        }).orElse(false);
    }
}
