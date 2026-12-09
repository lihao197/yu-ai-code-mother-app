package com.lcp.yuaicodemother.core.saver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.charset.StandardCharsets;

/**
 * 模板类一般用来定义流程
 * 定义的流程方法，一般写final，流程不能被子类重写
 * 具体的实现在子类中进行重写
 */
@Component
public abstract class CodeFileSaverTemplate<T> {


    private static final String FILE_SAVE_ROOT_DIR = System.getProperty("user.dir") + "/tmp/code_output";

    /**
     * 保存对象到文件的方法
     * @param result 需要保存的对象
     * @return 返回保存后的文件对象
     */
    protected abstract void saveFile(T result, String dir);

    /**
     * 模版方法 保存代码的标准流程
     * @param result
     * @return File
     */
    public final File saveCode(T result){
        // 1.验证参数
        validateParam(result);
        // 2.构建文件唯一路径
        String baseDirPath = getUniquePath();
        // 3.调用子类方法，保存文件
        saveFile(result, baseDirPath);
        // 4.返回文件对象
        return new File(baseDirPath);
    }

    protected void validateParam(T result) {
        ThrowUtils.throwIf(null == result, ErrorCode.PARAMS_ERROR, "参数不能为空");
    }


    protected final void saveSingleFile(String path, String fileName, String fileContent) {
        ThrowUtils.throwIf(StrUtil.isBlank(fileContent), ErrorCode.PARAMS_ERROR, "文件内容不能为空");
        String filePath = path + File.separator + fileName;
        FileUtil.writeString(fileContent, filePath, StandardCharsets.UTF_8);
    }

    // 生成文件类型 + 雪花算法
    protected String getUniquePath() {
        String bizType = getCodeType().getValue();
        String uniqueDirName = StrUtil.format("{}_{}", bizType, IdUtil.getSnowflake().nextIdStr());
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDirName;
        // 创建文件目录
        FileUtil.mkdir(dirPath);
        return dirPath;
    }

    protected abstract CodeGenTypeEnum getCodeType();
}
