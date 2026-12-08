package com.servicehub.dto;
import jakarta.validation.constraints.*;
public record UserUpdateDTO(@NotBlank @Size(min=2,max=100) String fullName,@Size(max=20) String phone,@Size(max=2000) String bio,@Size(max=500) String avatarUrl) {}
