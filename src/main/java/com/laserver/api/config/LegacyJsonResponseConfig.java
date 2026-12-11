package com.laserver.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import org.springframework.http.HttpHeaders;

@Configuration
class LegacyJsonResponseConfig {
    // Legacy clients allocate the response buffer from Content-Length.
    @Bean
    MappingJackson2HttpMessageConverter legacyJsonConverter(ObjectMapper mapper) {
        return new MappingJackson2HttpMessageConverter(mapper) {
            @Override
            protected void writeInternal(Object value, Type type, HttpOutputMessage response) throws IOException {
                var bytes = new ByteArrayOutputStream();
                super.writeInternal(value, type, new HttpOutputMessage() {
                    public HttpHeaders getHeaders() { return response.getHeaders(); }
                    public ByteArrayOutputStream getBody() { return bytes; }
                });
                response.getHeaders().setContentLength(bytes.size());
                bytes.writeTo(response.getBody());
            }
        };
    }
}
