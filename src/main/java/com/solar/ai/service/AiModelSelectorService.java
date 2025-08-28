package com.solar.ai.service;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class AiModelSelectorService {

    @Autowired
    @Qualifier("openAiChatClient")
    private ChatClient openAiChatClient;
    
    @Autowired
    @Qualifier("dashscopeChatClient")
    private ChatClient qwenChatClient;
    
    @Autowired
    @Qualifier("openAiEmbeddingClient")
    private EmbeddingClient openAiEmbeddingClient;
    
    @Autowired
    @Qualifier("dashscopeEmbeddingClient")
    private EmbeddingClient qwenEmbeddingClient;

    public enum AiModel {
        OPENAI("openai"),
        QWEN("qwen"),
        AUTO("auto");

        private final String value;

        AiModel(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * 获取聊天客户端
     */
    public ChatClient getChatClient(AiModel model) {
        switch (model) {
            case OPENAI:
                return openAiChatClient;
            case QWEN:
                return qwenChatClient;
            case AUTO:
            default:
                // 默认使用Qwen，如果不可用则使用OpenAI
                try {
                    return qwenChatClient;
                } catch (Exception e) {
                    return openAiChatClient;
                }
        }
    }

    /**
     * 获取嵌入客户端
     */
    public EmbeddingClient getEmbeddingClient(AiModel model) {
        switch (model) {
            case OPENAI:
                return openAiEmbeddingClient;
            case QWEN:
                return qwenEmbeddingClient;
            case AUTO:
            default:
                // 默认使用Qwen，如果不可用则使用OpenAI
                try {
                    return qwenEmbeddingClient;
                } catch (Exception e) {
                    return openAiEmbeddingClient;
                }
        }
    }

    /**
     * 根据任务类型推荐AI模型
     */
    public AiModel recommendModel(String taskType) {
        switch (taskType.toLowerCase()) {
            case "intent_recognition":
            case "api_selection":
            case "analysis":
                // 对于复杂的推理任务，推荐使用Qwen
                return AiModel.QWEN;
            case "embedding":
            case "vector_search":
                // 对于向量化任务，推荐使用Qwen
                return AiModel.QWEN;
            default:
                return AiModel.AUTO;
        }
    }

    /**
     * 检查模型可用性
     */
    public boolean isModelAvailable(AiModel model) {
        try {
            switch (model) {
                case OPENAI:
                    return openAiChatClient != null;
                case QWEN:
                    return qwenChatClient != null;
                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
}
