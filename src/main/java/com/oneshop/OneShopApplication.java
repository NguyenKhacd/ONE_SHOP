package com.oneshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Main class cho ứng dụng OneShop
 * Hỗ trợ WAR deployment cho các server như Tomcat
 */
@SpringBootApplication
public class OneShopApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(OneShopApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(OneShopApplication.class);
    }
}

