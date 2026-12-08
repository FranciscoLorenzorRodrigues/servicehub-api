package com.servicehub.dto;
import com.servicehub.model.RequestStatus; import jakarta.validation.constraints.NotNull;
public record StatusUpdateDTO(@NotNull RequestStatus status){}
