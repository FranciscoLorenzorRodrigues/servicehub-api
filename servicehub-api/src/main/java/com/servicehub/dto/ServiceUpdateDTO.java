package com.servicehub.dto;
import com.servicehub.model.ServiceCategory;import jakarta.validation.constraints.*;import java.math.BigDecimal;
public record ServiceUpdateDTO(@NotBlank @Size(min=3,max=150) String title,@Size(max=2000) String description,@NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") BigDecimal price,@NotNull ServiceCategory category,Boolean active){}
