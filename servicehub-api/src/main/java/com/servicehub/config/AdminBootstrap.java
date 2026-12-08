package com.servicehub.config;
import com.servicehub.model.User;import com.servicehub.repository.UserRepository;import org.springframework.beans.factory.annotation.Value;import org.springframework.boot.ApplicationArguments;import org.springframework.boot.ApplicationRunner;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;import org.springframework.stereotype.Component;
@Component public class AdminBootstrap implements ApplicationRunner {
 private final UserRepository users;@Value("${ADMIN_EMAIL:}")private String email;@Value("${ADMIN_PASSWORD:}")private String password;@Value("${ADMIN_NAME:Administrador}")private String name;
 public AdminBootstrap(UserRepository users){this.users=users;}
 @Override public void run(ApplicationArguments args){if(email.isBlank()&&password.isBlank())return;if(email.isBlank()||password.length()<12)throw new IllegalStateException("Configure ADMIN_EMAIL e ADMIN_PASSWORD (mínimo 12 caracteres) juntos.");String normalized=email.trim().toLowerCase();if(users.existsByEmailIgnoreCase(normalized))return;User u=new User();u.setFullName(name);u.setEmail(normalized);u.setPasswordHash(new BCryptPasswordEncoder().encode(password));u.setRole("ADMIN");u.setIsActive(true);users.save(u);}
}
