package com.servicehub.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.servicehub.dto.*; import com.servicehub.model.User; import com.servicehub.security.JwtService; import com.servicehub.service.UserService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.bind.annotation.*; import java.net.URI; import java.util.Map;
@RestController @RequestMapping("/api/v1/auth") public class AuthController {
 private final UserService users; private final JwtService jwt; public AuthController(UserService u,JwtService j){users=u;jwt=j;}
 @PostMapping("/register") public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO r){User u=users.createUser(r);return ResponseEntity.created(URI.create("/api/v1/users/"+u.getId())).body(UserResponseDTO.from(u));}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody LoginRequestDTO r){User u=users.authenticate(r);return Map.of("accessToken",jwt.generateToken(u),"tokenType","Bearer","expiresIn",86400);}
 @GetMapping("/me") public UserResponseDTO me(@AuthenticationPrincipal Jwt jwtToken){return UserResponseDTO.from(users.findById(jwtToken.getClaim("uid")));}
}
