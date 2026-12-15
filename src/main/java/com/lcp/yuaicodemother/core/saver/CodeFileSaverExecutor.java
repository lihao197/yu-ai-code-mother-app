package com.lcp.yuaicodemother.core.saver;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import com.lcp.yuaicodemother.exception.BusinessException;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;

import java.io.File;

/**
 * 文件保存执行器
 */
public class CodeFileSaverExecutor {


    private static final HtmlCodeFileSaverTemplate htmlCodeFileSaverTemplate = new HtmlCodeFileSaverTemplate();

    private static final MultiFileCodeFileSaverTemplate multiFileCodeFileSaverTemplate = new MultiFileCodeFileSaverTemplate();

    public static File fileSaver(Object result, CodeGenTypeEnum type, App app) {
        return switch (type){
            case HTML -> htmlCodeFileSaverTemplate.saveCode((HtmlCodeResult) result, app);
            case MULTI_FILE -> multiFileCodeFileSaverTemplate.saveCode((MultifileCodeResult) result, app);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        };
    }
}
