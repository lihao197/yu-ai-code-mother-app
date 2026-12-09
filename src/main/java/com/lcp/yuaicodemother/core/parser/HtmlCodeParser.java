package com.lcp.yuaicodemother.core.parser;

import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.hutool.core.util.EscapeUtil.unescape;


public class HtmlCodeParser implements CodeParser<HtmlCodeResult>{

    // 优先匹配 JSON 里的 content 字段
    private static final String REGEX_JSON_CONTENT = "(?s)\"content\"\\s*:\\s*\"(.*)\"\\s*";

    // 匹配原始 HTML 标签（兜底）
    public static final String REGEX_HTML = "(?is)(<!DOCTYPE html>.*?</html>|<html.*?</html>)";

    public HtmlCodeResult parseCode(String content) {
        HtmlCodeResult result = new HtmlCodeResult();
        if (StrUtil.isBlank(content)) return result;

        String htmlStr = "";

        // 1. 优先从 JSON 的 content 字段中提取（针对你提供的 tool_call 格式）
        if (content.contains("\"content\"") || content.contains("<tool_call>")) {
            Matcher m = Pattern.compile(REGEX_JSON_CONTENT).matcher(content);
            if (m.find()) {
                htmlStr = m.group(1);
            }
        }

        // 2. 如果没提取到（或者不是 JSON 格式），直接用正则强抠 HTML 标签
        if (StrUtil.isBlank(htmlStr)) {
            htmlStr = extractByRegex(content, REGEX_HTML);
        }

        // 3. 🚨 核心：强力的反转义处理，把脏数据洗干净
        result.setHtmlCode(unescape(htmlStr));
        return result;
    }

    private String extractByRegex(String text, String regex) {
        if (StrUtil.isBlank(text)) return "";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            int groupCount = matcher.groupCount();
            for (int i = 1; i <= groupCount; i++) {
                String extracted = matcher.group(i);
                if (StrUtil.isNotBlank(extracted)) {
                    return cleanMarkdown(extracted.trim());
                }
            }
        }
        return "";
    }

    private String cleanMarkdown(String str) {
        if (StrUtil.isBlank(str)) return "";
        return str.replaceAll("(?m)^\\s*```.*?$", "").trim();
    }

    /**
     * 🚨 强力反转义：将字面量的 \n 和 \" 变成真实的换行和引号
     */
    private String unescape(String str) {
        if (StrUtil.isBlank(str)) return "";
        return str.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

}
