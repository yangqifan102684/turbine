package com.turbine.controller.dto;

import com.turbine.service.dto.ZhipuAiResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    private Boolean success;

    private String message;

    private ZhipuAiResponse data;

    public static ChatResponse success(ZhipuAiResponse data) {
        return ChatResponse.builder()
                .success(true)
                .message("调用成功")
                .data(data)
                .build();
    }

    public static ChatResponse error(String message) {
        return ChatResponse.builder()
                .success(false)
                .message(message)
                .build();
    }
}
