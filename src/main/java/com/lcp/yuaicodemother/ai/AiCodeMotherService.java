package com.lcp.yuaicodemother.ai;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

public interface AiCodeMotherService {

    @SystemMessage(fromResource = "./prompts/single-html-prompt.txt")
    HtmlCodeResult htmlGenerate(@UserMessage String userMessage);

    @SystemMessage(fromResource = "./prompts/multi-file-prompt.txt")
    MultifileCodeResult multifileGenerate(@UserMessage String userMessage);

    /**
     * Streaming output. cannot user structured output.
     * we need a parser.
     * 流式输出无法使用结构化输出格式，需要自己写一个代码解析器。
     */

    @SystemMessage(fromResource = "./prompts/single-html-prompt.txt")
    Flux<String> htmlGenerateStream(@UserMessage String userMessage);

    @SystemMessage(fromResource = "./prompts/multi-file-prompt.txt")
    Flux<String> multifileGenerateStream(@UserMessage String userMessage);
}

