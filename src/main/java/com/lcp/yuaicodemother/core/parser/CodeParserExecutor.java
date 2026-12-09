package com.lcp.yuaicodemother.core.parser;

import com.lcp.yuaicodemother.exception.BusinessException;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;

/**
 * 执行器模式，有点像门面模式，但是重点在于执行。
 * 而门面模式重点在于统一入口，内部协调。
 */
public class CodeParserExecutor {

    private static final HtmlCodeParser htmlCodeParser = new HtmlCodeParser();
    private static final MultiFileCodeParser multiFileCodeParser = new MultiFileCodeParser();

    /**
     * 代码解析器执行
     * @param content
     * @param type
     * @return
     */
    public static Object codeParser(String content, CodeGenTypeEnum type) {
        return switch (type){
            case HTML -> htmlCodeParser.parseCode(content);
            case MULTI_FILE -> multiFileCodeParser.parseCode(content);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "unsupported code type: " + type);
        };
    }
}
