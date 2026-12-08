package com.servicehub.dto;
import com.servicehub.model.User; import java.time.LocalDateTime;
public record UserResponseDTO(Long id,String fullName,String email,String role,String phone,String bio,String avatarUrl,boolean active,LocalDateTime createdAt,LocalDateTime updatedAt) { public static UserResponseDTO from(User u){return new UserResponseDTO(u.getId(),u.getFullName(),u.getEmail(),u.getRole(),u.getPhone(),u.getBio(),u.getAvatarUrl(),Boolean.TRUE.equals(u.getIsActive()),u.getCreatedAt(),u.getUpdatedAt());} }
