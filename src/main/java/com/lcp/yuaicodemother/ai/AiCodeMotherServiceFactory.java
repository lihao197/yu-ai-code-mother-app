package com.lcp.yuaicodemother.ai;

import com.lcp.yuaicodemother.tools.FileSaveTool;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeMotherServiceFactory {

    @Resource
    private ChatModel chatModel;

/*    @Resource
    private ChatMemoryProvider chatMemoryProvider;*/

    @Resource
    private StreamingChatModel streamingChatModel;

    @Bean
    public AiCodeMotherService aiCodeMotherService() {
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(5);
        AiCodeMotherService aiCodeHelperService = AiServices.builder(AiCodeMotherService.class)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)
                // .chatMemory(chatMemory)
                // .chatMemoryProvider()
                //.tools(new FileSaveTool())
                .build();
        return aiCodeHelperService;
    }
}
