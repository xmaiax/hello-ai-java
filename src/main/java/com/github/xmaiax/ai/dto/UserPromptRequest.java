package com.github.xmaiax.ai.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import lombok.experimental.Accessors;

@Data @Accessors(chain = true)
public class UserPromptRequest {
  @NotBlank(message = "Message cannot be blank or null.") private String message;
  @NotNull @Min(128) @Max(128_000) private Integer tokens;
  @NotNull @PositiveOrZero private Float temperature;
  @Hidden private UUID session;
}
