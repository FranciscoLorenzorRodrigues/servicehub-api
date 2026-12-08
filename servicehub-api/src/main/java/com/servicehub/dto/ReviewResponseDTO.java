package com.servicehub.dto;
import com.servicehub.model.Review; import java.time.LocalDateTime;
public record ReviewResponseDTO(Long id,Long requestId,Long serviceId,Long reviewerId,String reviewerName,Short rating,String comment,LocalDateTime createdAt){public static ReviewResponseDTO from(Review r){return new ReviewResponseDTO(r.getId(),r.getRequest().getId(),r.getRequest().getService().getId(),r.getReviewer().getId(),r.getReviewer().getFullName(),r.getRating(),r.getComment(),r.getCreatedAt());}}
