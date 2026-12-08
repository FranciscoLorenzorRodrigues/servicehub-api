package com.servicehub.dto;
import jakarta.validation.constraints.*;
public record ReviewCreateDTO(@NotNull @Min(1) @Max(5) Short rating,@Size(max=1000) String comment){}
