package com.lcp.yuaicodemother.core.saver;

import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import org.springframework.stereotype.Service;

import java.io.File;
@Service
public class MultiFileCodeFileSaverTemplate extends CodeFileSaverTemplate<MultifileCodeResult> {
    @Override
    public void saveFile(MultifileCodeResult multifileCodeResult, String dirPath) {
        saveSingleFile(dirPath, "index.html", multifileCodeResult.getHtmlCode());
        saveSingleFile(dirPath, "script.js", multifileCodeResult.getJsCode());
        saveSingleFile(dirPath, "style.css", multifileCodeResult.getCssCode());
    }

    @Override
    public CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    public void validateParam(MultifileCodeResult multifileCodeResult) {
        ThrowUtils.throwIf(multifileCodeResult.getHtmlCode() == null, ErrorCode.SYSTEM_ERROR, "htmlCode is null");
    }
}
