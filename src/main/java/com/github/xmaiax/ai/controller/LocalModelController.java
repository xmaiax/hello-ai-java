package com.github.xmaiax.ai.controller;

import java.util.UUID;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.xmaiax.ai.configuration.AmqpConfiguration;
import com.github.xmaiax.ai.dto.UserPromptRequest;
import com.github.xmaiax.ai.dto.UserPromptResponse;
import com.github.xmaiax.ai.service.ModelService;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping(
  path = { LocalModelController.ENDPOINT_SUFFIX, },
  produces = { MediaType.APPLICATION_JSON_VALUE, })
@RequiredArgsConstructor public class LocalModelController {

  public static final String ENDPOINT_SUFFIX = "/v1/local-model";

  private final AmqpTemplate amqpTemplate;

  @PostMapping
  @Operation(summary = "Send a new prompt to the broker.")
  public ResponseEntity<UserPromptResponse> create(@Valid @RequestBody final UserPromptRequest userPromptRequest) {
    this.amqpTemplate.convertAndSend(AmqpConfiguration.INPUT_QUEUE, userPromptRequest.setSession(UUID.randomUUID()));
    return ResponseEntity.status(HttpStatus.CREATED).body(new UserPromptResponse().setRequest(userPromptRequest));
  }

  private final ModelService modelService;

  @GetMapping(path = { "/{session}", })
  @Operation(summary = "Retrieve prompt output after processing.")
  public ResponseEntity<UserPromptResponse> retrieve(
      @PathVariable(name = "session", required = true) final UUID session) {
    final UserPromptResponse response = this.modelService.retrieveResponse(session);
    return ResponseEntity.status(response == null ? HttpStatus.NO_CONTENT : HttpStatus.OK).body(response);
  }

}
