package com.turbine.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.turbine.service.dto.ZhipuAiRequest;
import com.turbine.service.dto.ZhipuAiResponse;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
public class ZhipuAiService {

    private static final String API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final OkHttpClient client;

    public ZhipuAiService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    /**
     * 调用智谱大模型
     *
     * @param apiKey  API Key，格式为 id.secret
     * @param model   模型名称，如 glm-4, glm-3-turbo 等
     * @param message 用户消息
     * @return 模型完整响应
     */
    public ZhipuAiResponse chat(String apiKey, String model, String message) {
        List<ZhipuAiRequest.Message> messages = Arrays.asList(
                ZhipuAiRequest.Message.builder()
                        .role("user")
                        .content(message)
                        .build()
        );
        return chat(apiKey, model, messages, null, null, null);
    }

    /**
     * 调用智谱大模型（完整参数）
     *
     * @param apiKey      API Key，格式为 id.secret
     * @param model       模型名称，如 glm-4, glm-3-turbo 等
     * @param messages    消息列表
     * @param temperature 温度参数，控制随机性 (0-1)
     * @param topP        核采样参数 (0-1)
     * @param maxTokens   最大输出token数
     * @return 模型完整响应
     */
    public ZhipuAiResponse chat(String apiKey, String model, List<ZhipuAiRequest.Message> messages,
                       Double temperature, Double topP, Integer maxTokens) {
        try {
            // 生成JWT token
            String token = generateToken(apiKey);

            // 构建请求
            ZhipuAiRequest request = ZhipuAiRequest.builder()
                    .model(model)
                    .messages(messages)
                    .temperature(temperature != null ? temperature : 0.7)
                    .topP(topP != null ? topP : 0.9)
                    .maxTokens(maxTokens != null ? maxTokens : 1024)
                    .stream(false)
                    .build();

            String jsonBody = objectMapper.writeValueAsString(request);

            log.info("调用智谱AI API，模型: {}, 请求体: {}", model, jsonBody);

            // 构建HTTP请求
            RequestBody body = RequestBody.create(
                    jsonBody,
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request httpRequest = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Authorization", "Bearer " + token)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            // 发送请求
            try (Response response = client.newCall(httpRequest).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    log.error("智谱AI API调用失败，状态码: {}, 响应: {}", response.code(), responseBody);
                    throw new RuntimeException("智谱AI API调用失败: " + responseBody);
                }

                // 解析响应
                ZhipuAiResponse aiResponse = objectMapper.readValue(
                        responseBody,
                        ZhipuAiResponse.class
                );

                // 检查错误
                if (aiResponse.getError() != null) {
                    log.error("智谱AI返回错误: {}", aiResponse.getError().getMessage());
                    throw new RuntimeException("智谱AI返回错误: " + aiResponse.getError().getMessage());
                }

                // 检查响应内容
                if (aiResponse.getChoices() != null && !aiResponse.getChoices().isEmpty()) {
                    String content = aiResponse.getChoices().get(0).getMessage().getContent();
                    log.info("智谱AI调用成功，返回内容长度: {}", content.length());
                    return aiResponse;
                }

                throw new RuntimeException("智谱AI返回为空");
            }

        } catch (Exception e) {
            log.error("调用智谱AI失败", e);
            throw new RuntimeException("调用智谱AI失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成智谱AI所需的JWT token
     *
     * @param apiKey API Key，格式为 id.secret
     * @return JWT token
     */
    private String generateToken(String apiKey) {
        try {
            String[] parts = apiKey.split("\\.");
            if (parts.length != 2) {
                throw new IllegalArgumentException("API Key格式不正确，应为 id.secret 格式");
            }

            String id = parts[0];
            String secret = parts[1];

            // JWT HS256算法要求密钥至少32字节（256位）
            // 如果secret不足32字节，需要填充
            byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
            if (secretBytes.length < 32) {
                byte[] paddedKey = new byte[32];
                System.arraycopy(secretBytes, 0, paddedKey, 0, secretBytes.length);
                secretBytes = paddedKey;
            }

            // 使用secret创建签名密钥
            SecretKey key = Keys.hmacShaKeyFor(secretBytes);

            // 获取当前时间戳和过期时间
            long now = Instant.now().getEpochSecond();
            long exp = now + 3600; // 1小时后过期

            // 生成JWT
            String token = Jwts.builder()
                    .setHeaderParam("alg", "HS256")
                    .setHeaderParam("sign_type", "SIGN")
                    .claim("api_key", id)
                    .claim("exp", exp)
                    .claim("timestamp", now)
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();

            log.debug("生成JWT token成功，API Key ID: {}", id);
            return token;

        } catch (Exception e) {
            log.error("生成JWT token失败", e);
            throw new RuntimeException("生成JWT token失败: " + e.getMessage(), e);
        }
    }

    /**
     * 流式调用智谱大模型（暂不实现）
     *
     * @param apiKey   API Key
     * @param model    模型名称
     * @param messages 消息列表
     */
    public void chatStream(String apiKey, String model, List<ZhipuAiRequest.Message> messages) {
        throw new UnsupportedOperationException("流式调用暂未实现");
    }
}
