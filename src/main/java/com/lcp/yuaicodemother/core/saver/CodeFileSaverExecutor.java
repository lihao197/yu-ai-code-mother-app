package com.lcp.yuaicodemother.core.saver;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import com.lcp.yuaicodemother.exception.BusinessException;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * 文件保存执行器
 */
public class CodeFileSaverExecutor {


    private static HtmlCodeFileSaverTemplate htmlCodeFileSaverTemplate = new HtmlCodeFileSaverTemplate();

    private static MultiFileCodeFileSaverTemplate multiFileCodeFileSaverTemplate = new MultiFileCodeFileSaverTemplate();

    public static File fileSaver(Object result, CodeGenTypeEnum type) {
        return switch (type){
            case HTML -> htmlCodeFileSaverTemplate.saveCode((HtmlCodeResult) result);
            case MULTI_FILE -> multiFileCodeFileSaverTemplate.saveCode((MultifileCodeResult) result);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        };
    }
}
