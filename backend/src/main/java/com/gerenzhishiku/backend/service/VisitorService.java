package com.gerenzhishiku.backend.service;

import com.gerenzhishiku.backend.entity.Visitor;
import com.gerenzhishiku.backend.repository.VisitorRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VisitorService {
    private final VisitorRepository visitorRepository;
    private final PasswordEncoder passwordEncoder;
    
    public Optional<Visitor> findById(Long id) {
        return visitorRepository.findById(id);
    }
    
    public Optional<Visitor> findByNickname(String nickname) {
        return visitorRepository.findByNickname(nickname);
    }
    
    public Optional<Visitor> findBySessionId(String sessionId) {
        return visitorRepository.findBySessionId(sessionId);
    }
    
    public Optional<Visitor> getCurrentVisitor(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        
        Long visitorId = (Long) session.getAttribute("visitorId");
        if (visitorId != null) {
            return visitorRepository.findById(visitorId);
        }
        
        return Optional.empty();
    }
    
    @Transactional
    public Visitor getOrCreateVisitor(String nickname, String email, String website, HttpServletRequest request) {
        if (nickname == null || nickname.trim().isEmpty()) {
            nickname = "游客" + generateRandomSuffix();
        }
        
        Optional<Visitor> existingOpt = visitorRepository.findByNickname(nickname);
        if (existingOpt.isPresent()) {
            Visitor visitor = existingOpt.get();
            visitor.setLastIp(getClientIp(request));
            visitor.setLastLoginAt(LocalDateTime.now());
            return visitorRepository.save(visitor);
        }
        
        Visitor visitor = new Visitor();
        visitor.setNickname(nickname);
        if (email != null && !email.trim().isEmpty()) {
            visitor.setEmail(email.trim());
        }
        if (website != null && !website.trim().isEmpty()) {
            visitor.setWebsite(website.trim());
        }
        visitor.setLastIp(getClientIp(request));
        visitor.setIsBanned(false);
        visitor.setSessionId(UUID.randomUUID().toString());
        visitor.setLastLoginAt(LocalDateTime.now());
        
        return visitorRepository.save(visitor);
    }
    
    @Transactional
    public Visitor registerVisitor(String nickname, String email, String password, String website) {
        if (visitorRepository.existsByNickname(nickname)) {
            throw new RuntimeException("昵称已被使用");
        }
        if (email != null && visitorRepository.existsByEmail(email)) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        Visitor visitor = new Visitor();
        visitor.setNickname(nickname);
        visitor.setEmail(email);
        visitor.setPassword(passwordEncoder.encode(password));
        if (website != null && !website.trim().isEmpty()) {
            visitor.setWebsite(website.trim());
        }
        visitor.setIsBanned(false);
        visitor.setSessionId(UUID.randomUUID().toString());
        
        return visitorRepository.save(visitor);
    }
    
    @Transactional
    public Optional<Visitor> loginVisitor(String nickname, String password, HttpServletRequest request) {
        Optional<Visitor> visitorOpt = visitorRepository.findByNickname(nickname);
        if (visitorOpt.isEmpty()) {
            return Optional.empty();
        }
        
        Visitor visitor = visitorOpt.get();
        if (visitor.getPassword() == null || !passwordEncoder.matches(password, visitor.getPassword())) {
            return Optional.empty();
        }
        
        if (Boolean.TRUE.equals(visitor.getIsBanned())) {
            throw new RuntimeException("您的账号已被封禁");
        }
        
        visitor.setLastLoginAt(LocalDateTime.now());
        visitor.setLastIp(getClientIp(request));
        visitor.setSessionId(UUID.randomUUID().toString());
        
        HttpSession session = request.getSession(true);
        session.setAttribute("visitorId", visitor.getId());
        session.setAttribute("visitorNickname", visitor.getNickname());
        
        return Optional.of(visitorRepository.save(visitor));
    }
    
    @Transactional
    public void logoutVisitor(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("visitorId");
            session.removeAttribute("visitorNickname");
            session.invalidate();
        }
    }
    
    @Transactional
    public Optional<Visitor> updateVisitor(Long id, String email, String website, String avatar) {
        return visitorRepository.findById(id).map(visitor -> {
            if (email != null) {
                visitor.setEmail(email);
            }
            if (website != null) {
                visitor.setWebsite(website);
            }
            if (avatar != null) {
                visitor.setAvatar(avatar);
            }
            return visitorRepository.save(visitor);
        });
    }
    
    @Transactional
    public boolean changePassword(Long id, String oldPassword, String newPassword) {
        Optional<Visitor> visitorOpt = visitorRepository.findById(id);
        if (visitorOpt.isEmpty()) {
            return false;
        }
        
        Visitor visitor = visitorOpt.get();
        if (visitor.getPassword() == null || !passwordEncoder.matches(oldPassword, visitor.getPassword())) {
            return false;
        }
        
        visitor.setPassword(passwordEncoder.encode(newPassword));
        visitorRepository.save(visitor);
        return true;
    }
    
    private String generateRandomSuffix() {
        return String.format("%06d", (int) (Math.random() * 1000000));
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
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
