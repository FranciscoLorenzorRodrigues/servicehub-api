package com.servicehub.dto;
import jakarta.validation.constraints.*; import java.time.LocalDateTime;
public record RequestCreateDTO(@NotNull @Positive Long serviceId,@Future LocalDateTime scheduledAt,@Size(max=1000) String notes){}
