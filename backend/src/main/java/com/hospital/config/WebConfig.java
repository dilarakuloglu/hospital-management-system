package com.hospital.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Yayında React uygulaması static/randevu klasöründen gelir (npm run build oraya yazar).
    // Spring klasör adresinde index.html'i kendisi açmadığı için /randevu/ isteğini ona yönlendiriyoruz
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/randevu", "/randevu/");
        registry.addViewController("/randevu/").setViewName("forward:/randevu/index.html");
    }
}
