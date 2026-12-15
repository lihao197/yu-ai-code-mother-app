package com.lcp.yuaicodemother.core.parser;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CodeParserExecutorTest {

    @Test
    void shouldParseTruncatedMarkdownHtml() {
        String content = """
                这是一个可直接运行的个人博客主页 HTML 文档，包含首页、关于、文章、联系四个主要区域，并自带深色模式切换和滚动动画效果。
                ```html
                <!DOCTYPE html>
                <html lang="zh-CN" data-theme="light">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <meta name="description" content="林小满的个人博客 —— 记录前端开发、设计与日常学习">
                  <title>林小满 · 个人博客</title>
                  <link rel="stylesheet" href="style.css">
                </head>
                <body>
                  <header class="site-header" id="siteHeader">
                    <a href="#home" class="logo">小满<span>.</span></a>
                  </header>
                  <article class="post-card reveal">
                    <h3 class="post-title">用 CSS Grid 搭建响应式布局的五个技巧</h3>
                """;

        HtmlCodeResult htmlResult = (HtmlCodeResult) CodeParserExecutor.codeParser(content, CodeGenTypeEnum.HTML);
        Assertions.assertNotNull(htmlResult);
        Assertions.assertTrue(containsHtmlDocument(htmlResult.getHtmlCode()), htmlResult.getHtmlCode());

        MultifileCodeResult multiResult = (MultifileCodeResult) CodeParserExecutor.codeParser(content, CodeGenTypeEnum.MULTI_FILE);
        Assertions.assertTrue(containsHtmlDocument(multiResult.getHtmlCode()), multiResult.getHtmlCode());
    }

    @Test
    void shouldParseCompleteHtmlDocument() {
        String content = """
                随便写一段描述：
                <!DOCTYPE html>
                <html>
                <head>
                    <title>测试页面</title>
                </head>
                <body>
                    <h1>Hello World!</h1>
                </body>
                </html>
                结束描述
                """;
        HtmlCodeResult result = (HtmlCodeResult) CodeParserExecutor.codeParser(content, CodeGenTypeEnum.HTML);
        Assertions.assertTrue(result.getHtmlCode().contains("</html>"));
        Assertions.assertTrue(result.getHtmlCode().startsWith("<!DOCTYPE html>"));
    }

    private static boolean containsHtmlDocument(String html) {
        return html != null && html.contains("<!DOCTYPE html>") && html.contains("<html");
    }
}
