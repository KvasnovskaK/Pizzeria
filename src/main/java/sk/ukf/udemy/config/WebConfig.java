package sk.ukf.udemy.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // obrázky pizze
        registry
                .addResourceHandler("/images/pizza/**")
                .addResourceLocations("file:uploads/images/pizza/");

        // 🔹 PROFILOVÉ FOTKY POUŽÍVATEĽOV


        registry.addResourceHandler("/uploads/profile/**")
                .addResourceLocations("file:uploads/images/profile/");

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");

    }
}
