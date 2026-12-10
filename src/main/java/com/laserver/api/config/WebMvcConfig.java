package com.laserver.api.config;

import cn.hutool.json.JSONNull;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Web MVC 配置：
 * 1. 兼容 Sky 客户端使用 application/octet-stream 或 text/plain 发送 JSON 请求体；
 * 2. 支持 Jackson 将 Hutool 的 JSONNull 序列化为标准 JSON null。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer hutoolJsonNullCustomizer() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(JSONNull.class, new JsonSerializer<>() {
            @Override
            public void serialize(JSONNull value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeNull();
            }
        });
        return builder -> builder.modulesToInstall(module);
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {
                List<MediaType> mediaTypes = new ArrayList<>(jacksonConverter.getSupportedMediaTypes());
                mediaTypes.add(MediaType.APPLICATION_OCTET_STREAM);
                mediaTypes.add(MediaType.TEXT_PLAIN);
                jacksonConverter.setSupportedMediaTypes(mediaTypes);
            }
        }
    }
}
