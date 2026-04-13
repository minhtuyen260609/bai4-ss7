package org.example.bai4ss7.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.example.bai4ss7.service.FoodService;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {
    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024;
    private static final long MAX_REQUEST_SIZE = 2L * 1024 * 1024;

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{AppConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        try {
            Files.createDirectories(Paths.get(FoodService.STORAGE_DIRECTORY));
        } catch (IOException exception) {
            throw new IllegalStateException("Khong the tao thu muc luu file tam.", exception);
        }

        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                FoodService.STORAGE_DIRECTORY,
                MAX_FILE_SIZE,
                MAX_REQUEST_SIZE,
                0
        );
        registration.setMultipartConfig(multipartConfig);
    }
}
