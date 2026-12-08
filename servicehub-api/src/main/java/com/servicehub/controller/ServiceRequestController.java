package com.servicehub.controller;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.servicehub.dto.*;import com.servicehub.model.*;import com.servicehub.service.RequestService;import jakarta.validation.Valid;import org.springframework.data.domain.*;import org.springframework.http.*;import org.springframework.security.oauth2.jwt.Jwt;import org.springframework.web.bind.annotation.*;import java.net.URI;
@RestController @RequestMapping("/api/v1/service-requests") public class ServiceRequestController {
 private final RequestService requests;public ServiceRequestController(RequestService r){requests=r;}
 @PostMapping public ResponseEntity<RequestResponseDTO> create(@Valid @RequestBody RequestCreateDTO d,@AuthenticationPrincipal Jwt jwt){var r=requests.create(d,jwt.getClaim("uid"));return ResponseEntity.created(URI.create("/api/v1/service-requests/"+r.getId())).body(RequestResponseDTO.from(r));}
 @GetMapping public Page<RequestResponseDTO> list(@RequestParam(required=false)RequestStatus status,@RequestParam(required=false)String role,@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC)Pageable p,@AuthenticationPrincipal Jwt jwt){return requests.list(jwt.getClaim("uid"),jwt.getClaimAsStringList("roles").contains("ADMIN"),p,status,role).map(RequestResponseDTO::from);}
 @GetMapping("/{id}") public RequestResponseDTO get(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){return RequestResponseDTO.from(requests.get(id,jwt.getClaim("uid"),jwt.getClaimAsStringList("roles").contains("ADMIN")));}
 @PatchMapping("/{id}/status") public RequestResponseDTO status(@PathVariable Long id,@Valid @RequestBody StatusUpdateDTO d,@AuthenticationPrincipal Jwt jwt){return RequestResponseDTO.from(requests.changeStatus(id,d.status(),jwt.getClaim("uid"),jwt.getClaimAsStringList("roles").contains("ADMIN")));}
 @PostMapping("/{id}/reviews") public ResponseEntity<ReviewResponseDTO> review(@PathVariable Long id,@Valid @RequestBody ReviewCreateDTO d,@AuthenticationPrincipal Jwt jwt){var r=requests.createReview(id,d,jwt.getClaim("uid"));return ResponseEntity.created(URI.create("/api/v1/reviews/"+r.getId())).body(ReviewResponseDTO.from(r));}
}
