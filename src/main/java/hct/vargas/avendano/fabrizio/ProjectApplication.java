package hct.vargas.avendano.fabrizio;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "ValExpress API - Sistema de Gestión de Envíos y Paquetería",
        version = "1.0.0",
        description = "Microservicio Maestro CRUD (HACKATHON ASE252S3) desarrollado con Spring Boot, JDK 25, WebFlux R2DBC y Microsoft SQL Server.",
        contact = @Contact(name = "Fabrizio Vargas Avendaño")
    )
)
public class ProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectApplication.class, args);
    }

    @Bean
    public WebFluxConfigurer corsConfigurer() {
        return new WebFluxConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOriginPatterns("*")
                    .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .exposedHeaders("Content-Disposition");
            }
        };
    }
}
