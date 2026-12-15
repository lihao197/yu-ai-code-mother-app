package com.lcp.yuaicodemother.core;

import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.io.File;
import java.util.List;

@SpringBootTest
@Slf4j
class AiCodeGeneratorFacadeTest {

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    public void testGenerateCode() {
        String msg = "帮我生成一个个人主页，三年ZTE程序员，喜欢打篮球，旅行，记录生活。目前在学习AI应用，用的是鱼皮的。不超过20行。";
        File file = aiCodeGeneratorFacade.generateAndSaveFileCode(msg, CodeGenTypeEnum.MULTI_FILE, new App());
        Assertions.assertNotNull(file);
    }

    @Test
    public void testGenerateCodeStream() {
        String msg = "帮我生成一个登录个人主页界面，三年ZTE程序员，喜欢打篮球，旅行，记录生活。目前在学习AI应用，用的是鱼皮的。不超过50行。";
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(msg, CodeGenTypeEnum.HTML,new App());
        List<String> list = codeStream.collectList().block();

        Assertions.assertNotNull(list);

        String completedContent = String.join("", list);
        log.info("completedContent:{}", completedContent);
        Assertions.assertNotNull(completedContent);
    }


}