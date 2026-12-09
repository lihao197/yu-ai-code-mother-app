package com.lcp.yuaicodemother.ai.model;


import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

@Data
@Description("多文件输出结果的结构化")
public class MultifileCodeResult {

    @Description("html代码")
    private String htmlCode;

    @Description("css代码")
    private String cssCode;

    @Description("js代码")
    private String jsCode;

    @Description("代码的描述")
    private String description;
}
