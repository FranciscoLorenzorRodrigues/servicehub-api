package com.servicehub.dto;
import jakarta.validation.constraints.*;
public record UserRequestDTO(@NotBlank @Size(min=2,max=100) String fullName,@NotBlank @Email @Size(max=255) String email,@NotBlank @Size(min=8,max=72) @Pattern(regexp="^(?=.*[A-Z])(?=.*\\d).+$",message="A senha deve conter uma letra maiúscula e um número") String password,@NotBlank @Pattern(regexp="CLIENT|PROVIDER",message="Papel deve ser CLIENT ou PROVIDER") String role) { public UserRequestDTO(String fullName,String email,String password){this(fullName,email,password,"CLIENT");} }
