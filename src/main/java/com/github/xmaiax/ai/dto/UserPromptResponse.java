package com.github.xmaiax.ai.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data @Accessors(chain = true)
public class UserPromptResponse {
  private UserPromptRequest request;
  private String output;
};
