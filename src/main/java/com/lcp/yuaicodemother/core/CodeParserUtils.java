package com.lcp.yuaicodemother.core;

import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Deprecated
public class CodeParserUtils {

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

    public static MultifileCodeResult extractMultifileCode(String content) {
        MultifileCodeResult result = new MultifileCodeResult();
        if (StrUtil.isBlank(content)) return result;

        result.setHtmlCode(unescape(extractByRegex(content, REGEX_HTML)));
        result.setCssCode(unescape(extractByRegex(content, REGEX_CSS)));
        result.setJsCode(unescape(extractByRegex(content, REGEX_JS)));
        return result;
    }

    public static HtmlCodeResult extractHtmlCode(String content) {
        HtmlCodeResult result = new HtmlCodeResult();
        if (StrUtil.isBlank(content)) return result;

        result.setHtmlCode(unescape(extractByRegex(content, REGEX_HTML)));
        return result;
    }

    // ================= 核心修复：动态获取分组数量 =================
    public static String extractByRegex(String text, String regex) {
        if (StrUtil.isBlank(text)) return "";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);

        // 必须用 while 循环，防止匹配到空标签（如 <script src="..."></script>）导致直接退出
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

    private static String cleanMarkdown(String str) {
        if (StrUtil.isBlank(str)) return "";
        return str.replaceAll("(?m)^\\s*```.*?$", "").trim();
    }

    private static String unescape(String str) {
        if (StrUtil.isBlank(str)) return "";
        return str.replace("\\n", "\n")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}