package com.github.xmaiax.ai;

import static org.springframework.boot.SpringApplication.run;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j @SpringBootApplication public class Application {

  public static void main(String[] args) { run(Application.class, args); }

  @Value("${server.port}") private Integer webServerPort;
  @Value("${spring.profiles.active}") private String activeProfiles;

  @PostConstruct public void startedMessage() {
    log.info("Service starting in port {} [profile: {}]", this.webServerPort, this.activeProfiles);
  }

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper().registerModule(new JavaTimeModule())
      .setDefaultPropertyInclusion(Include.NON_NULL)
      .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, Boolean.FALSE)
      .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, Boolean.FALSE)
      .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, Boolean.FALSE);
  }

  @Bean public OpenAPI openAPI(
      @Value("${info.app.name}") final String appName,
      @Value("${info.app.description}") final String appDescription,
      @Value("${info.app.version}") final String appVersion,
      @Value("${info.app.url}") final String appUrl) {
    return new OpenAPI().info(new Info().title(appName).description(appDescription).version(appVersion))
      .externalDocs(new ExternalDocumentation().description("Code Repository").url(appUrl));
  }

}
