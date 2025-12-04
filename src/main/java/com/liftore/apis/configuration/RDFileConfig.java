package com.liftore.apis.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

@Configuration
public class RDFileConfig implements WebMvcConfigurer {

    @Value("${file.upload.path}")
    private String UPLOAD_PATH;
    @Value("${file.load.path}")
    private String LOAD_PATH;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        //images
        registry.addResourceHandler(LOAD_PATH + "**")
                .addResourceLocations("file:" + UPLOAD_PATH)
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic());
    }
}
