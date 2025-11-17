package com.example.common;


import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.filter.CorsFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/*
* 跨域处理
* */
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOrigin("*");//允许所有域名跨域
        corsConfiguration.addAllowedHeader("*");//允许所有请求头跨域
        corsConfiguration.addAllowedMethod("*");//允许所有请求方法跨域
        source.registerCorsConfiguration("/**",corsConfiguration);//对所有接口都进行跨域配置
        return new CorsFilter(source);
    }
}
