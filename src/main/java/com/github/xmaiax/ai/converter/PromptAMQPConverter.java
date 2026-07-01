package com.github.xmaiax.ai.converter;

import java.io.IOException;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.xmaiax.ai.dto.UserPromptRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j @RequiredArgsConstructor
@Component public class PromptAMQPConverter implements MessageConverter {

  private final ObjectMapper objectMapper;

  @Override
  public Message toMessage(final Object object, final MessageProperties messageProperties) throws MessageConversionException {
    try { return new Message(this.objectMapper.writeValueAsBytes(object)); }
    catch(final JsonProcessingException jpExcp) {
      final MessageConversionException excp = new MessageConversionException("Failed to convert UserPromptRequest to JSON.", jpExcp);
      log.error(excp.getMessage(), jpExcp);
      throw excp;
    }
  }

  @Override
  public Object fromMessage(final Message message) throws MessageConversionException {
    try { return this.objectMapper.readValue(message.getBody(), UserPromptRequest.class); }
    catch(final IOException ioExcp) {
      final MessageConversionException excp = new MessageConversionException("Failed to convert UserPromptRequest from JSON.", ioExcp);
      log.error(excp.getMessage(), ioExcp);
      throw excp;
    }
  }

}
