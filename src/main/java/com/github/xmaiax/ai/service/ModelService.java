package com.github.xmaiax.ai.service;

import java.io.IOException;
import java.util.UUID;

import com.github.xmaiax.ai.dto.UserPromptRequest;
import com.github.xmaiax.ai.dto.UserPromptResponse;
import com.github.xmaiax.ai.enumeration.ZooModelOption;

public interface ModelService {
  void initializeModel(final ZooModelOption zooModelOption) throws IOException;
  String execute(final UUID session, final String prompt, final int tokens, final float temperature);
  void saveSessionOutput(final UserPromptRequest userPromptRequest, final String output);
  UserPromptResponse retrieveResponse(final UUID session);
}
