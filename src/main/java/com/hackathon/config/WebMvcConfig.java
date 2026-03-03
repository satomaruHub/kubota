package com.hackathon.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC の追加設定。アイコン画像の配信パスを登録する。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path iconsPath = Paths.get(uploadDir).resolve("icons").toAbsolutePath();
        String location = "file:" + iconsPath.toString() + "/";
        registry.addResourceHandler("/images/icons/**")
                .addResourceLocations(location);
    }
}
