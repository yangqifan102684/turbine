package com.turbine.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    @NotBlank(message = "API Key不能为空")
    private String apiKey;

    @NotBlank(message = "模型名称不能为空")
    private String model;

    @NotBlank(message = "消息内容不能为空")
    private String message;

    private Double temperature;

    private Double topP;

    private Integer maxTokens;
}
