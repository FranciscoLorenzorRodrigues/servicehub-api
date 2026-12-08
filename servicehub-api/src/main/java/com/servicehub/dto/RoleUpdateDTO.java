package com.servicehub.dto;
import jakarta.validation.constraints.Pattern; import jakarta.validation.constraints.NotBlank;
public record RoleUpdateDTO(@NotBlank @Pattern(regexp="CLIENT|PROVIDER|ADMIN") String role) {}
