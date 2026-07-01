package com.github.xmaiax.ai.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.github.xmaiax.ai.configuration.AmqpConfiguration;
import com.github.xmaiax.ai.dto.UserPromptRequest;
import com.github.xmaiax.ai.service.ModelService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j @RequiredArgsConstructor
@Component public class UserPromptListener {

  private final ModelService modelService;

  @RabbitListener(queues = { AmqpConfiguration.INPUT_QUEUE, })
  public void inputListener(final UserPromptRequest userPromptRequest) {
    log.info("Executing and saving prompt: {}", userPromptRequest);
    this.modelService.saveSessionOutput(userPromptRequest, this.modelService.execute(
      userPromptRequest.getSession(),
      userPromptRequest.getMessage(),
      userPromptRequest.getTokens(),
      userPromptRequest.getTemperature()));
  }

}
