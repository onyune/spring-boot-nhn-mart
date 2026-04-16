package com.nhnacademy.springbootnhnmart.config;

import com.nhnacademy.springbootnhnmart.interceptor.AuthCheckInterceptor;
import com.nhnacademy.springbootnhnmart.interceptor.LoginCheckInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Bean
    public MultipartResolver multipartResolver(){
        return new StandardServletMultipartResolver();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginCheckInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/logout",
                        "/error",
                        "/css/**",
                        "/favicon.ico"
                );

        registry.addInterceptor(new AuthCheckInterceptor())
                .addPathPatterns("/cs/admin/**");

    }
}
