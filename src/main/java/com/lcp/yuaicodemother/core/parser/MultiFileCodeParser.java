package com.lcp.yuaicodemother.core.parser;

import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;

import static cn.hutool.core.util.EscapeUtil.unescape;
import static com.lcp.yuaicodemother.core.CodeParserUtils.*;


public class MultiFileCodeParser implements CodeParser<MultifileCodeResult> {

    public static final String REGEX_HTML = "(?is)(<!DOCTYPE html>.*?</html>|<html.*?</html>)";

    @Override
    public MultifileCodeResult parseCode(String content) {
        MultifileCodeResult result = new MultifileCodeResult();
        if (StrUtil.isBlank(content)) return result;

        result.setHtmlCode(unescape(extractByRegex(content, REGEX_HTML)));
        result.setCssCode(unescape(extractByRegex(content, REGEX_CSS)));
        result.setJsCode(unescape(extractByRegex(content, REGEX_JS)));
        return result;
    }
}

