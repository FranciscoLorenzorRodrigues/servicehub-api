package com.servicehub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name",nullable=false,length=100) private String fullName;
 @Column(nullable=false,unique=true,length=255) private String email;
 @Column(name="password_hash",nullable=false) private String passwordHash;
 @Column(nullable=false,length=20) private String role="CLIENT";
 @Column(length=20) private String phone;
 @Column(columnDefinition="TEXT",length=2000) private String bio;
 @Column(name="avatar_url",length=500) private String avatarUrl;
 @Column(name="is_active",nullable=false) private Boolean isActive=true;
 @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void update(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public String getRole(){return role;} public void setRole(String v){role=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getBio(){return bio;} public void setBio(String v){bio=v;}
 public String getAvatarUrl(){return avatarUrl;} public void setAvatarUrl(String v){avatarUrl=v;}
 public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
