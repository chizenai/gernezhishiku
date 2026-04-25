package com.gerenzhishiku.backend.controller;

import com.gerenzhishiku.backend.dto.VisitorDTO;
import com.gerenzhishiku.backend.dto.VisitorLoginRequest;
import com.gerenzhishiku.backend.dto.VisitorRegisterRequest;
import com.gerenzhishiku.backend.entity.Visitor;
import com.gerenzhishiku.backend.service.VisitorService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/visitors")
@RequiredArgsConstructor
public class VisitorController {
    
    private final VisitorService visitorService;
    
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody VisitorRegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Visitor visitor = visitorService.registerVisitor(
                request.getNickname(),
                request.getEmail(),
                request.getPassword(),
                request.getWebsite()
            );
            
            response.put("success", true);
            response.put("visitor", toDTO(visitor));
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
        @RequestBody VisitorLoginRequest request,
        HttpServletRequest httpRequest
    ) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Visitor> visitorOpt = visitorService.loginVisitor(
                request.getNickname(),
                request.getPassword(),
                httpRequest
            );
            
            if (visitorOpt.isPresent()) {
                response.put("success", true);
                response.put("visitor", toDTO(visitorOpt.get()));
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "昵称或密码错误");
                return ResponseEntity.status(401).body(response);
            }
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Boolean>> logout(HttpServletRequest request) {
        visitorService.logoutVisitor(request);
        Map<String, Boolean> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<VisitorDTO> getCurrentVisitor(HttpServletRequest request) {
        Optional<Visitor> visitorOpt = visitorService.getCurrentVisitor(request);
        return visitorOpt
            .map(visitor -> ResponseEntity.ok(toDTO(visitor)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/me")
    public ResponseEntity<Map<String, Object>> updateProfile(
        @RequestBody Map<String, String> updates,
        HttpServletRequest request
    ) {
        Map<String, Object> response = new HashMap<>();
        Optional<Visitor> visitorOpt = visitorService.getCurrentVisitor(request);
        
        if (visitorOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "未登录");
            return ResponseEntity.status(401).body(response);
        }
        
        Visitor visitor = visitorOpt.get();
        String email = updates.get("email");
        String website = updates.get("website");
        String avatar = updates.get("avatar");
        
        Optional<Visitor> updated = visitorService.updateVisitor(
            visitor.getId(),
            email,
            website,
            avatar
        );
        
        if (updated.isPresent()) {
            response.put("success", true);
            response.put("visitor", toDTO(updated.get()));
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PutMapping("/me/password")
    public ResponseEntity<Map<String, Object>> changePassword(
        @RequestBody Map<String, String> passwords,
        HttpServletRequest request
    ) {
        Map<String, Object> response = new HashMap<>();
        Optional<Visitor> visitorOpt = visitorService.getCurrentVisitor(request);
        
        if (visitorOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "未登录");
            return ResponseEntity.status(401).body(response);
        }
        
        String oldPassword = passwords.get("oldPassword");
        String newPassword = passwords.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            response.put("success", false);
            response.put("message", "请提供旧密码和新密码");
            return ResponseEntity.badRequest().body(response);
        }
        
        boolean changed = visitorService.changePassword(
            visitorOpt.get().getId(),
            oldPassword,
            newPassword
        );
        
        if (changed) {
            response.put("success", true);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "旧密码错误");
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    private VisitorDTO toDTO(Visitor visitor) {
        VisitorDTO dto = new VisitorDTO();
        dto.setId(visitor.getId());
        dto.setNickname(visitor.getNickname());
        dto.setEmail(visitor.getEmail());
        dto.setAvatar(visitor.getAvatar());
        dto.setWebsite(visitor.getWebsite());
        dto.setLastLoginAt(visitor.getLastLoginAt());
        dto.setCreatedAt(visitor.getCreatedAt());
        return dto;
    }
}
