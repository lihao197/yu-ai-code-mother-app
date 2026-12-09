package com.lcp.yuaicodemother.ai.model;


import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * Html输出结果的结构化
 */
@Data
@Description("Html输出结果的结构化")
public class HtmlCodeResult {

    @Description("html代码")
    private String htmlCode;

    @Description("html代码的描述")
    private String description;
}
