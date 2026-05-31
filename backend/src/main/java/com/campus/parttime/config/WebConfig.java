package com.campus.parttime.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web 配置：注册 JWT 拦截器，定义需鉴权的路径
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 强制 JSON 响应 Content-Type 为 application/json;charset=utf-8
        MappingJackson2HttpMessageConverter jackson = new MappingJackson2HttpMessageConverter();
        jackson.setSupportedMediaTypes(List.of(
                new MediaType("application", "json", java.nio.charset.StandardCharsets.UTF_8),
                new MediaType("text", "json", java.nio.charset.StandardCharsets.UTF_8)
        ));
        converters.add(0, jackson);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/job/list",          // 岗位列表公开
                        "/api/job/detail/**",     // 岗位详情公开
                        "/api/evaluation/job/**"  // 评价列表公开
                );
    }
}
