package com.lcp.yuaicodemother.core.parser;

import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;


public class MultiFileCodeParser implements CodeParser<MultifileCodeResult> {

    public static final String REGEX_HTML = "(?is)(<!DOCTYPE html>.*?</html>|<html.*?</html>)";

    public static final String REGEX_CSS =
            "(?is)" +
                    "\"cssCode\"\\s*:\\s*\"(.*?)(?<!\\\\)\"" +
                    "|<style[^>]*>(.*?)</style>" +
                    "|((?:[a-zA-Z0-9\\s,\\.#:\\[\\]>-]+\\{[^{}]*\\}\\s*)+)";

    public static final String REGEX_JS =
            "(?is)" +
                    "\"jsCode\"\\s*:\\s*\"(.*?)(?<!\\\\)\"" +
                    "|<script[^>]*>(.*?)</script>" +
                    "|((?:document|window|console|function|const|let|var)[\\s\\S]*?)(?=\\n\\s*[\\u4e00-\\u9fa5]|$)";

    @Override
    public MultifileCodeResult parseCode(String content) {
        MultifileCodeResult result = new MultifileCodeResult();
        if (StrUtil.isBlank(content)) {
            return result;
        }

        result.setHtmlCode(CodeBlockExtractor.extractHtml(content));

        String cssCode = CodeBlockExtractor.extractCss(content);
        if (StrUtil.isBlank(cssCode)) {
            cssCode = CodeBlockExtractor.extractByRegex(content, REGEX_CSS);
        }
        result.setCssCode(cssCode);

        String jsCode = CodeBlockExtractor.extractJs(content);
        if (StrUtil.isBlank(jsCode)) {
            jsCode = CodeBlockExtractor.extractByRegex(content, REGEX_JS);
        }
        result.setJsCode(jsCode);
        return result;
    }
}
