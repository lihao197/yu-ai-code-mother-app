package org.lcp.practice.yuaicodemother.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域解决配置
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 解决跨域问题，当后端端口号和前端请求端口号不同，则属于跨域，
     * 项目有可视化修改功能，修改已生成的产品，会存在跨域问题，则需要解决。
     * @param registry
     */
    @Override
    public void addCorsMappings(org.springframework.web.servlet.config.annotation.CorsRegistry registry) {
        // 覆盖所有请求
        registry.addMapping("/**")
                // 允许发送Cookie
                .allowCredentials(true)
                // 放行哪些域名 (就必须用 patterns, 否则 * 会和 allowCredentials 冲突)
                .allowedOriginPatterns("*")
                // .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("*");
    }
}
