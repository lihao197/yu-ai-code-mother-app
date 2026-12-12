package com.lcp.yuaicodemother.core;

import com.lcp.yuaicodemother.ai.AiCodeMotherService;
import com.lcp.yuaicodemother.ai.model.HtmlCodeResult;
import com.lcp.yuaicodemother.ai.model.MultifileCodeResult;
import com.lcp.yuaicodemother.core.parser.CodeParserExecutor;
import com.lcp.yuaicodemother.core.saver.CodeFileSaverExecutor;
import com.lcp.yuaicodemother.exception.ErrorCode;
import com.lcp.yuaicodemother.exception.ThrowUtils;
import com.lcp.yuaicodemother.model.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;

/**
 * AI代码生成门面类，组合代码生成和保存功能
 * 整合AI调用，以及后续的文件写入功能
 */
@Service
@Slf4j
public class AiCodeGeneratorFacade {

    @Resource
    private AiCodeMotherService aiCodeMotherService;

    //region old code
    /**
     *  Generate and save file
     * @param userMessage
     * @param codeGenTypeEnum
     * @return
     */
    /*public File generateAndSaveFile(String userMessage, CodeGenTypeEnum codeGenTypeEnum) {
        ThrowUtils.throwIf(null == codeGenTypeEnum, ErrorCode.PARAMS_ERROR, "codeGenTypeEnum不能为空");

        return switch (codeGenTypeEnum) {
            case HTML -> generateAndSaveHtmlCode(userMessage);
            case MULTI_FILE -> generateAndSaveMultiFileCode(userMessage);
            default -> {
                String errorMsg = String.format("不支持的代码生成类型:%s", codeGenTypeEnum);
                throw new RuntimeException(errorMsg);
            }
        };
    }

    private File generateAndSaveMultiFileCode(String userMessage) {
        MultifileCodeResult multifileCodeResult = aiCodeMotherService.multifileGenerate(userMessage);
        File file = CodeFileSaver.saveMultiFile(multifileCodeResult);
        return file;
    }

    private File generateAndSaveHtmlCode(String userMessage) {
        HtmlCodeResult htmlCodeResult = aiCodeMotherService.htmlGenerate(userMessage);
        File file = CodeFileSaver.saveHtmlFile(htmlCodeResult);
        return file;
    }

    *//**
     * 生成并保存代码文件，流式返回
     * @param userMessage
     * @param codeGenTypeEnum
     * @return Flux<String>
     *//*
    public Flux<String> generateAndSaveFileStream(String userMessage, CodeGenTypeEnum codeGenTypeEnum) {
        ThrowUtils.throwIf(null == codeGenTypeEnum, ErrorCode.PARAMS_ERROR, "codeGenTypeEnum不能为空");

        return switch (codeGenTypeEnum) {
            case HTML -> generateAndSaveHtmlCodeStream(userMessage);
            case MULTI_FILE -> generateAndSaveMultiFileCodeStream(userMessage);
            default -> {
                String errorMsg = String.format("不支持的代码生成类型:%s", codeGenTypeEnum);
                throw new RuntimeException(errorMsg);
            }
        };
    }

    *//**
     * 生成并保存多文件代码流的处理方法
     * @param userMessage 用户输入的消息
     * @return 返回一个Flux<String>流，用于异步处理代码生成和保存
     *//*
    private Flux<String> generateAndSaveMultiFileCodeStream(String userMessage) {
        // 调用AI代码生成服务，生成多文件代码流
        Flux<String> result = aiCodeMotherService.multifileGenerateStream(userMessage);
        // 使用StringBuilder来累积代码片段
        StringBuilder codeBuilder = new StringBuilder();

        // 返回处理后的Flux流，对每个代码片段进行处理
        return result.doOnNext(chunk ->{
            // 实时收集代码片段，将每个片段追加到StringBuilder中
            codeBuilder.append(chunk);
        }).doOnComplete(()->{
            try{
                // 代码片段收集完毕，开始解析完整代码
                String htmlStr = codeBuilder.toString();
                // 提取HTML代码内容
                MultifileCodeResult multifileCodeResult = CodeParserUtils.extractMultifileCode(htmlStr);
                // 保存到文件
                File file = CodeFileSaver.saveMultiFile(multifileCodeResult);
                log.info("生成文件成功:{}", file.getAbsolutePath());
            }catch (Exception e){
                log.error("保存失败：{}", e.getMessage());
            }
        });
    }

    *//**
     * 生成并保存HTML代码
     * @return Flux<String>
     *//*
    private Flux<String> generateAndSaveHtmlCodeStream(String userMessage) {
        Flux<String> result = aiCodeMotherService.htmlGenerateStream(userMessage);
        StringBuilder codeBuilder = new StringBuilder();

        return result.doOnNext(chunk ->{
            // 实时收集代码片段
            codeBuilder.append(chunk);
        }).doOnComplete(()->{
            try{
                // 代码片段收集完毕，开始解析
                String htmlStr = codeBuilder.toString();
                // 提取HTML代码内容
                HtmlCodeResult htmlCodeResult = CodeParserUtils.extractHtmlCode(htmlStr);
                // 保存到文件
                File file = CodeFileSaver.saveHtmlFile(htmlCodeResult);
                log.info("生成文件成功:{}", file.getAbsolutePath());
            }catch (Exception e){
                log.error("保存失败：{}",e.getMessage());
            }
        });
    }*/
    //endregion




    public File generateAndSaveFileCode(String userMessage, CodeGenTypeEnum codeGenTypeEnum, String appId) {
        ThrowUtils.throwIf(null == codeGenTypeEnum, ErrorCode.PARAMS_ERROR, "codeGenTypeEnum不能为空");

        return switch (codeGenTypeEnum) {
            case HTML -> {
                HtmlCodeResult codeResult = aiCodeMotherService.htmlGenerate(userMessage);
                yield CodeFileSaverExecutor.fileSaver(codeResult, codeGenTypeEnum, appId);
            }
            case MULTI_FILE -> {
                MultifileCodeResult codeResult = aiCodeMotherService.multifileGenerate(userMessage);
                yield CodeFileSaverExecutor.fileSaver(codeResult, codeGenTypeEnum, appId);
            }
            default -> {
                String errorMsg = String.format("不支持的代码生成类型:%s", codeGenTypeEnum);
                throw new RuntimeException(errorMsg);
            }
        };
    }


    public Flux<String> generateAndSaveCodeStream(String userMessage, CodeGenTypeEnum codeGenTypeEnum, String appId) {
        ThrowUtils.throwIf(null == codeGenTypeEnum, ErrorCode.PARAMS_ERROR, "codeGenTypeEnum不能为空");

        return switch (codeGenTypeEnum) {
            case HTML -> {
                Flux<String> result = aiCodeMotherService.htmlGenerateStream(userMessage);
                yield processCodeStream(result, codeGenTypeEnum, appId);
            }
            case MULTI_FILE -> {
                Flux<String> result = aiCodeMotherService.multifileGenerateStream(userMessage);
                yield processCodeStream(result, codeGenTypeEnum, appId);
            }
            default -> {
                String errorMsg = String.format("不支持的代码生成类型:%s", codeGenTypeEnum);
                throw new RuntimeException(errorMsg);
            }
        };
    }

    private Flux<String> processCodeStream(Flux<String> result, CodeGenTypeEnum codeGenTypeEnum, String appId) {
        // 🚨 换成 StringBuffer 保证线程安全
        StringBuffer codeBuilder = new StringBuffer();

        return result.doOnSubscribe(sub -> log.info("=== 1. 流开始订阅 ==="))
                .doOnNext(chunk ->{
            // 实时收集代码片段
            codeBuilder.append(chunk);
        }).doOnError(error -> {
            // 🚨 核心：捕捉底层 langchain4j 的异常
            log.error("=== 3. 流发生异常！ ===", error);
        }).doOnComplete(()->{
            try{
                // 代码片段收集完毕，开始解析
                String contentStr = codeBuilder.toString();
                // 使用执行器解析代码
                Object object = CodeParserExecutor.codeParser(contentStr, codeGenTypeEnum);
                // 使用执行器保存到文件
                File file = CodeFileSaverExecutor.fileSaver(object, codeGenTypeEnum, appId);
                log.info("生成文件成功:{}", file.getAbsolutePath());
            }catch (Exception e){
                log.error("保存失败：{}",e.getMessage());
            }
        });
    }
}
