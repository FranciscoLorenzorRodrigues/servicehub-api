package com.servicehub.service;
import com.servicehub.dto.*; import com.servicehub.exception.ResourceNotFoundException; import com.servicehub.model.User; import com.servicehub.repository.*; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.List;
import com.servicehub.exception.InvalidCredentialsException;
@Service @Transactional
public class UserService {
 private final UserRepository users; private final ServiceRepository services; private final ServiceRequestRepository requests; private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
 public UserService(UserRepository users){this(users,null,null);}
 @org.springframework.beans.factory.annotation.Autowired
 public UserService(UserRepository users,ServiceRepository services,ServiceRequestRepository requests){this.users=users;this.services=services;this.requests=requests;}
 public User createUser(UserRequestDTO r){String email=r.email().trim().toLowerCase();if(users.existsByEmail(email)||users.existsByEmailIgnoreCase(email))throw new IllegalStateException("E-mail já cadastrado.");User u=new User();u.setFullName(r.fullName().trim());u.setEmail(email);u.setPasswordHash(encoder.encode(r.password()));u.setRole(r.role());u.setIsActive(true);return users.save(u);}
 @Transactional(readOnly=true) public List<User> findAll(){return users.findAll();}
 @Transactional(readOnly=true) public org.springframework.data.domain.Page<User> findAll(org.springframework.data.domain.Pageable pageable){return users.findAll(pageable);}
 @Transactional(readOnly=true) public User findById(Long id){return users.findById(id).orElseThrow(()->new ResourceNotFoundException("Usuário não encontrado."));}
 public User updateUser(Long id,UserUpdateDTO d){User u=findById(id);u.setFullName(d.fullName().trim());u.setPhone(d.phone());u.setBio(com.servicehub.service.ServiceCatalogService.escape(d.bio()));u.setAvatarUrl(d.avatarUrl());return users.save(u);}
 public void deleteUser(Long id,Long actorId){User u=findById(id);if(id.equals(actorId))throw new IllegalStateException("Não é permitido excluir a própria conta.");ensureNoActiveRequests(u.getId());if("ADMIN".equals(u.getRole())&&users.countByRoleAndIsActiveTrue("ADMIN")<=1)throw new IllegalStateException("Não é possível desativar o último ADMIN.");deactivate(u);}
 public User changeRole(Long id,String role,Long actorId){if(id.equals(actorId))throw new IllegalStateException("Não é permitido alterar o próprio papel.");User u=findById(id);if("ADMIN".equals(u.getRole())&&users.countByRoleAndIsActiveTrue("ADMIN")<=1&& !"ADMIN".equals(role))throw new IllegalStateException("Não é possível remover o último ADMIN.");u.setRole(role);return users.save(u);}
 public User changeActive(Long id,boolean active,Long actorId){User u=findById(id);if(!active){if(id.equals(actorId))throw new IllegalStateException("Não é permitido desativar a própria conta.");ensureNoActiveRequests(id);if("ADMIN".equals(u.getRole())&&users.countByRoleAndIsActiveTrue("ADMIN")<=1)throw new IllegalStateException("Não é possível desativar o último ADMIN.");deactivate(u);}else u.setIsActive(true);return users.save(u);}
 private void ensureNoActiveRequests(Long id){var active=List.of(com.servicehub.model.RequestStatus.PENDING,com.servicehub.model.RequestStatus.ACCEPTED,com.servicehub.model.RequestStatus.IN_PROGRESS);if(requests.existsByClientIdAndStatusIn(id,active)||requests.existsActiveByProvider(id,active))throw new IllegalStateException("Usuário possui ordens ativas.");}
 private void deactivate(User u){u.setIsActive(false);services.findAll().stream().filter(s->s.getProvider().getId().equals(u.getId())).forEach(s->s.setIsActive(false));}

@Transactional(readOnly = true)
public User authenticate(LoginRequestDTO r) {
    User u = users.findByEmailIgnoreCase(r.email().trim())
        .orElseThrow(() ->
            new InvalidCredentialsException("Credenciais inválidas.")
        );

    if (!Boolean.TRUE.equals(u.getIsActive())
            || !encoder.matches(r.password(), u.getPasswordHash())) {
        throw new InvalidCredentialsException("Credenciais inválidas.");
    }

    return u;
}
}
