package com.lcp.yuaicodemother.ai;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.tools.FileSaveTool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class AiCodeMotherServiceFactoryTest {

    @Resource
    private AiCodeMotherService aiCodeMotherService;

    private final String promptHomePage = "帮我做一个个人主页，三年ZTE成员，java，做过前端，数据库，SQL性能优化等。CSU硕士毕业（机械专业）。喜欢打篮球，喜欢旅游。目前在学习AI应用开发";
    private final String promptResume = "帮我写一份网页版的简历，不超过20行。三年ZTE成员，java，做过前端，数据库，SQL性能优化等。CSU硕士毕业（机械专业）。喜欢打篮球，喜欢旅游。目前在学习AI应用开发";

    @Test
    public void testChat() {
        HtmlCodeResult htmlCodeResult = aiCodeMotherService.htmlGenerate(promptResume);
        log.info("result: {}", htmlCodeResult.getHtmlCode());
    }

    @Test
    public void testSaveToolDirectly() {
        FileSaveTool tool = new FileSaveTool();
        String result = tool.saveFile("test.html", "<h1>Test</h1>", "session-001");
        System.out.println(result); // 看看返回的是成功还是失败信息
    }

}