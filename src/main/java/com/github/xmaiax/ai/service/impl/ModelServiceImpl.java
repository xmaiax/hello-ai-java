package com.github.xmaiax.ai.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.github.tjake.jlama.model.AbstractModel;
import com.github.tjake.jlama.model.ModelSupport;
import com.github.tjake.jlama.model.functions.Generator;
import com.github.tjake.jlama.safetensors.prompt.PromptContext;
import com.github.tjake.jlama.util.Downloader;
import com.github.tjake.jlama.util.ProgressReporter;
import com.github.xmaiax.ai.dto.UserPromptRequest;
import com.github.xmaiax.ai.dto.UserPromptResponse;
import com.github.xmaiax.ai.enumeration.ZooModelOption;
import com.github.xmaiax.ai.service.ModelService;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j @RequiredArgsConstructor
@Service public class ModelServiceImpl implements ModelService {

  private AbstractModel model;

  @Value("${jlama.working-directory:./models}") private String workingDirectory;

  @Override public void initializeModel(final ZooModelOption zooModelOption) throws IOException {
    this.model = null;
    final Long time = System.currentTimeMillis();
    final File localModelPath = new Downloader(this.workingDirectory, zooModelOption.getValue())
        .withProgressReporter(new ProgressReporter() {
      private String currentFilename;
      @Override public void update(final String filename, final long sizeDownloaded, final long totalSize) {
        if(filename != null && !filename.equals(this.currentFilename)) {
          this.currentFilename = filename;
          log.info("Downloading file '{}' (total size: {} bytes)", this.currentFilename, totalSize);
        }
      }
    }).huggingFaceModel();
    log.info("Loading local model '{}' ({}B parameters)...", zooModelOption.getValue(), zooModelOption.getBillionsOfParameters());
    this.model = ModelSupport.loadModel(localModelPath, zooModelOption.getMemoryType(), zooModelOption.getQuantizationType());
    log.info("Local model loaded in {}ms!", System.currentTimeMillis() - time);
  }

  @Value("${jlama.model}") private ZooModelOption zooModelOption;

  @PostConstruct public void initialize() throws IOException {
    this.initializeModel(zooModelOption);
  }

  @Value("${jlama.system.prompt}") private String systemPrompt;

  private PromptContext promptContext;

  @Override
  public String execute(final UUID session, final String prompt, final int tokens, final float temperature) {
    if(this.model == null) {
      log.error("Model is not initialized!");
      return null;
    }
    final Long time = System.currentTimeMillis();
    this.promptContext = this.model.promptSupport()
      .map(x -> x.builder().addSystemMessage(this.systemPrompt).addUserMessage(prompt).build())
      .orElse(PromptContext.of(prompt));
    final Generator.Response response = this.model.generateBuilder()
      .session(session)
      .promptContext(this.promptContext)
      .ntokens(tokens)
      .temperature(temperature)
      .onTokenWithTimings((s, aFloat) -> {
        //...
      }).generate();
    log.info("Local model prompt executed in {}ms.", System.currentTimeMillis() - time);
    return response.responseText;
  }

  private final RedisTemplate<String, Object> redisTemplate;

  public void saveSessionOutput(final UserPromptRequest userPromptRequest, final String output) {
    //System.err.println(output);
    this.redisTemplate.opsForValue().set(userPromptRequest.getSession().toString(),
      new UserPromptResponse().setRequest(userPromptRequest).setOutput(output));
  }

  @Override
  public UserPromptResponse retrieveResponse(final UUID session) {
    return (UserPromptResponse) this.redisTemplate.opsForValue().get(session.toString());
  }

}
