package com.lcp.yuaicodemother.core.parser;

import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlCodeParser implements CodeParser<HtmlCodeResult> {

    private static final String REGEX_JSON_CONTENT = "(?s)\"content\"\\s*:\\s*\"(.*)\"\\s*";

    public HtmlCodeResult parseCode(String content) {
        HtmlCodeResult result = new HtmlCodeResult();
        if (StrUtil.isBlank(content)) {
            return result;
        }

        String htmlStr = "";
        if (content.contains("\"content\"") || content.contains("<tool_call>")) {
            Matcher m = Pattern.compile(REGEX_JSON_CONTENT).matcher(content);
            if (m.find()) {
                htmlStr = CodeBlockExtractor.unescape(m.group(1));
            }
        }

        if (!looksLikeHtml(htmlStr)) {
            htmlStr = CodeBlockExtractor.extractHtml(content);
        } else {
            htmlStr = CodeBlockExtractor.extractHtml(htmlStr);
            if (!looksLikeHtml(htmlStr)) {
                htmlStr = CodeBlockExtractor.extractHtml(content);
            }
        }

        result.setHtmlCode(htmlStr);
        return result;
    }

    private boolean looksLikeHtml(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }
        String lower = text.toLowerCase();
        return lower.contains("<!doctype html") || lower.contains("<html");
    }
}
