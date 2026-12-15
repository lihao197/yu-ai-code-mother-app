package com.lcp.yuaicodemother.controller;

import com.lcp.yuaicodemother.constants.AppConstant;
import com.lcp.yuaicodemother.model.entity.App;
import com.lcp.yuaicodemother.service.AppService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerMapping;

import java.io.File;
import java.util.regex.Pattern;

/**
 * 静态资源访问
 */
@RestController
@RequestMapping("/static")
public class StaticResourceController {

    // 应用生成根目录（用于浏览）
    private static final String PREVIEW_ROOT_DIR = AppConstant.CODE_GENERATE_ROOT_DIR;

    @jakarta.annotation.Resource
    private AppService appService;

    private static final Pattern VERSION_PATH_PATTERN = Pattern.compile("^/V\\d+(?:/.*)?$");

    /**
     * 提供静态资源访问，支持目录重定向
     * 访问格式：http://localhost:8123/api/static/{deployKey}[/{fileName}]
     */
    @GetMapping("/{appId}/**")
    public ResponseEntity<Resource> serveStaticResource(
            @PathVariable Long appId,
            HttpServletRequest request) {
        try {
            App app = appService.getById(appId);
            if (app == null) {
                return ResponseEntity.notFound().build();
            }

            // 2. 获取当前请求的剩余路径
            String requestMappingPath = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);

            String prefix = "/static/" + appId;
            String resourcePath = requestMappingPath.substring(prefix.length());

            // 3. 目录不带斜杠时，先重定向到带斜杠的地址
            if (resourcePath.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FOUND)
                        .header(HttpHeaders.LOCATION, request.getRequestURI() + "/")
                        .build();
            }

            boolean explicitVersion = VERSION_PATH_PATTERN.matcher(resourcePath).matches();

            if (!explicitVersion) {
                Integer currentVersion = app.getCurrentVersion();

                if (currentVersion != null && currentVersion > 0) {
                    // 请求根目录时读取当前版本的 index.html
                    if ("/".equals(resourcePath)) {
                        resourcePath = "/V" + currentVersion + "/index.html";
                    } else {
                        // 包括 script.js、style.css 等相对资源
                        resourcePath = "/V" + currentVersion + resourcePath;
                    }
                } else {
                    // 兼容还没有版本目录的旧应用
                    if ("/".equals(resourcePath)) {
                        resourcePath = "/index.html";
                    }
                }
            } else if (resourcePath.endsWith("/")) {
                resourcePath += "index.html";
            }

            // 默认返回 index.html
            if (resourcePath.equals("/")) {
                resourcePath = "/index.html";
            }
            // 构建文件路径
            String filePath = PREVIEW_ROOT_DIR + "/" + app.getCodeGenType() + "_" + appId + resourcePath;
            File file = new File(filePath);
            // 检查文件是否存在
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            // 返回文件资源
            Resource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .header("Content-Type", getContentTypeWithCharset(filePath))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).header(HttpHeaders.CACHE_CONTROL, "no-store").build();
        }
    }

    /**
     * 根据文件扩展名返回带字符编码的 Content-Type
     */
    private String getContentTypeWithCharset(String filePath) {
        if (filePath.endsWith(".html")) return "text/html; charset=UTF-8";
        if (filePath.endsWith(".css")) return "text/css; charset=UTF-8";
        if (filePath.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (filePath.endsWith(".png")) return "image/png";
        if (filePath.endsWith(".jpg")) return "image/jpeg";
        return "application/octet-stream";
    }
}
