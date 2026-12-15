package com.lcp.yuaicodemother.core.parser;

import cn.hutool.core.util.StrUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 从模型输出中提取代码块。兼容 Markdown 围栏、缺少闭合标签的截断文档。
 */
final class CodeBlockExtractor {

    private static final Pattern HTML_FENCE = Pattern.compile(
            "(?is)```(?:html|htm)\\s*\\R(.*?)(?:```|$)"
    );

    private static final Pattern HTML_DOCUMENT = Pattern.compile(
            "(?is)((?:<!DOCTYPE\\s+html\\b[^>]*>\\s*)?<html\\b.*?(?:</html>|$)|<!DOCTYPE\\s+html\\b.*?(?:</html>|$))"
    );

    private static final Pattern CSS_FENCE = Pattern.compile(
            "(?is)```(?:css)\\s*\\R(.*?)(?:```|$)"
    );

    private static final Pattern JS_FENCE = Pattern.compile(
            "(?is)```(?:js|javascript)\\s*\\R(.*?)(?:```|$)"
    );

    private CodeBlockExtractor() {
    }

    static String extractHtml(String content) {
        if (StrUtil.isBlank(content)) {
            return "";
        }
        String fromFence = firstGroup(HTML_FENCE, content);
        if (looksLikeHtml(fromFence)) {
            return unescape(cleanMarkdown(fromFence));
        }
        String fromDoc = firstGroup(HTML_DOCUMENT, content);
        if (StrUtil.isNotBlank(fromDoc)) {
            return unescape(cleanMarkdown(fromDoc));
        }
        return unescape(cleanMarkdown(extractHtmlByIndex(content)));
    }

    static String extractCss(String content) {
        if (StrUtil.isBlank(content)) {
            return "";
        }
        String fromFence = firstGroup(CSS_FENCE, content);
        if (StrUtil.isNotBlank(fromFence)) {
            return unescape(cleanMarkdown(fromFence));
        }
        return "";
    }

    static String extractJs(String content) {
        if (StrUtil.isBlank(content)) {
            return "";
        }
        String fromFence = firstGroup(JS_FENCE, content);
        if (StrUtil.isNotBlank(fromFence)) {
            return unescape(cleanMarkdown(fromFence));
        }
        return "";
    }

    static String extractByRegex(String text, String regex) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        Matcher matcher = Pattern.compile(regex).matcher(text);
        while (matcher.find()) {
            if (matcher.groupCount() == 0) {
                return unescape(cleanMarkdown(matcher.group()));
            }
            for (int i = 1; i <= matcher.groupCount(); i++) {
                String extracted = matcher.group(i);
                if (StrUtil.isNotBlank(extracted)) {
                    return unescape(cleanMarkdown(extracted));
                }
            }
            if (StrUtil.isNotBlank(matcher.group())) {
                return unescape(cleanMarkdown(matcher.group()));
            }
        }
        return "";
    }

    static String unescape(String str) {
        if (StrUtil.isBlank(str)) {
            return "";
        }
        return str.replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    static String cleanMarkdown(String str) {
        if (StrUtil.isBlank(str)) {
            return "";
        }
        return str.replaceAll("(?m)^\\s*```[a-zA-Z0-9]*\\s*$", "").trim();
    }

    private static boolean looksLikeHtml(String text) {
        if (StrUtil.isBlank(text)) {
            return false;
        }
        String lower = text.toLowerCase();
        return lower.contains("<!doctype html") || lower.contains("<html");
    }

    private static String firstGroup(Pattern pattern, String content) {
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            String group = matcher.groupCount() >= 1 ? matcher.group(1) : matcher.group();
            return group == null ? "" : group.trim();
        }
        return "";
    }

    private static String extractHtmlByIndex(String content) {
        int start = indexOfIgnoreCase(content, "<!DOCTYPE html");
        if (start < 0) {
            start = indexOfIgnoreCase(content, "<html");
        }
        if (start < 0) {
            return "";
        }
        int endTag = lastIndexOfIgnoreCase(content, "</html>");
        if (endTag >= start) {
            return content.substring(start, endTag + "</html>".length()).trim();
        }
        String rest = content.substring(start);
        int fenceEnd = rest.indexOf("```");
        if (fenceEnd > 0) {
            rest = rest.substring(0, fenceEnd);
        }
        return rest.trim();
    }

    private static int indexOfIgnoreCase(String text, String needle) {
        return text.toLowerCase().indexOf(needle.toLowerCase());
    }

    private static int lastIndexOfIgnoreCase(String text, String needle) {
        return text.toLowerCase().lastIndexOf(needle.toLowerCase());
    }
}
