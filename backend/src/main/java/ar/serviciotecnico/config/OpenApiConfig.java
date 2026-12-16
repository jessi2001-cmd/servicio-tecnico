package ar.serviciotecnico.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("API Servicio Técnico & Ventas")
            .version("1.0")
            .description("Gestión de órdenes de reparación, clientes, stock de accesorios, pagos y comprobantes PDF"));
    }
}
