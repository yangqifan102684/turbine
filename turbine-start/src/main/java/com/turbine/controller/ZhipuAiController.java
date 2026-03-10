package com.turbine.controller;

import com.turbine.controller.dto.ChatRequest;
import com.turbine.controller.dto.ChatResponse;
import com.turbine.service.dto.ZhipuAiRequest;
import com.turbine.service.dto.ZhipuAiResponse;
import com.turbine.service.ZhipuAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@Slf4j
@RestController
@RequestMapping("/zhipu")
@RequiredArgsConstructor
@Tag(name = "智谱AI", description = "智谱AI聊天接口")
public class ZhipuAiController {

    private final ZhipuAiService zhipuAiService;

    @PostMapping("/chat")
    @Operation(summary = "发送聊天消息", description = "调用智谱AI大模型进行对话")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        try {
            log.info("收到聊天请求，模型: {}, 消息: {}", request.getModel(), request.getMessage());

            // 将String message转换为List<Message>
            ZhipuAiRequest.Message message = ZhipuAiRequest.Message.builder()
                    .role("user")
                    .content(request.getMessage())
                    .build();

            ZhipuAiResponse aiResponse = zhipuAiService.chat(
                    request.getApiKey(),
                    request.getModel(),
                    Collections.singletonList(message),
                    request.getTemperature(),
                    request.getTopP(),
                    request.getMaxTokens()
            );

            ChatResponse chatResponse = ChatResponse.success(aiResponse);
            log.info("聊天请求处理成功，响应ID: {}", aiResponse.getId());

            return ResponseEntity.ok(chatResponse);

        } catch (Exception e) {
            log.error("聊天请求处理失败", e);
            ChatResponse errorResponse = ChatResponse.error("调用失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public ResponseEntity<ChatResponse> health() {
        return ResponseEntity.ok(ChatResponse.builder()
                .success(true)
                .message("智谱AI服务运行正常")
                .build());
    }
}
