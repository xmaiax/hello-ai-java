package com.github.xmaiax.ai.enumeration;

import com.github.tjake.jlama.safetensors.DType;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter public enum ZooModelOption {

   GEMMA2("unsloth/gemma-2-2b-it", DType.F32, DType.BF16, 2.0)
  ,QWEN2("Qwen/Qwen2-1.5B-Instruct", DType.F32, DType.BF16, 1.5)
  ,LLAMA("tjake/Llama-3.2-1B-Instruct-JQ4", DType.F32, DType.I8, 1.0)
  ;

  private final String value;
  private final DType memoryType;
  private final DType quantizationType;
  private final Double billionsOfParameters;

}
