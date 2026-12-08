package com.servicehub.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.servicehub.dto.*; import com.servicehub.model.User; import com.servicehub.service.UserService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/v1/users") public class UserController {
 private final UserService users; public UserController(UserService u){users=u;}
 @GetMapping @PreAuthorize("hasRole('ADMIN')") public org.springframework.data.domain.Page<UserResponseDTO> all(@org.springframework.data.web.PageableDefault(size=20,sort="createdAt",direction=org.springframework.data.domain.Sort.Direction.DESC) org.springframework.data.domain.Pageable pageable){return users.findAll(pageable).map(UserResponseDTO::from);}
 @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or @userController.isSelf(#id, authentication)") public UserResponseDTO get(@PathVariable Long id){return UserResponseDTO.from(users.findById(id));}
 public boolean isSelf(Long id,org.springframework.security.core.Authentication a){return a.getPrincipal() instanceof Jwt j&&id.equals(j.getClaim("uid"));}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN') or @userController.isSelf(#id, authentication)") public UserResponseDTO update(@PathVariable Long id,@Valid @RequestBody UserUpdateDTO d){return UserResponseDTO.from(users.updateUser(id,d));}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> delete(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){users.deleteUser(id,jwt.getClaim("uid"));return ResponseEntity.noContent().build();}
 @PatchMapping("/{id}/role") @PreAuthorize("hasRole('ADMIN')") public UserResponseDTO role(@PathVariable Long id,@Valid @RequestBody RoleUpdateDTO d,@AuthenticationPrincipal Jwt jwt){return UserResponseDTO.from(users.changeRole(id,d.role(),jwt.getClaim("uid")));}
 @PatchMapping("/{id}/active") @PreAuthorize("hasRole('ADMIN')") public UserResponseDTO active(@PathVariable Long id,@Valid @RequestBody ActiveUpdateDTO d,@AuthenticationPrincipal Jwt jwt){return UserResponseDTO.from(users.changeActive(id,d.active(),jwt.getClaim("uid")));}
}
