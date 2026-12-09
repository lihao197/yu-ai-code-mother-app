package com.lcp.yuaicodemother.core.saver;

import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.File;
@Component
public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult> {
    @Override
    public void saveFile(HtmlCodeResult result, String dirPath) {
        saveSingleFile(dirPath, "index.html", result.getHtmlCode());
    }

    @Override
    public CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    public void validateParam(HtmlCodeResult result) {
        ThrowUtils.throwIf(result == null, ErrorCode.SYSTEM_ERROR, "html code result is null");
    }
}
