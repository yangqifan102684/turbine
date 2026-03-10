package com.turbine.controller;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.DashScopeChatModel;

public class Test {

    public static void main(String[] args) {
        test();
    }

    public static void test() {
        ReActAgent agent = ReActAgent.builder()
                .name("Assistant")
                .sysPrompt("You are a helpful AI assistant.")
                .model(DashScopeChatModel.builder()
                        .apiKey("sk-40a701253fac4b799b9e60317105d7a7")
                        .modelName("qwen3-max")
                        .build())
                .build();

        Msg response = agent.call(Msg.builder()
                .textContent("Hello!")
                .build()).block();
        assert response != null;
        System.out.println(response.getTextContent());
    }
}
