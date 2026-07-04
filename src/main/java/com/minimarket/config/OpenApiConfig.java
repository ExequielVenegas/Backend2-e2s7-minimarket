package com.minimarket.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API REST - Minimarket Plus",
                version = "1.0.0",
                description = "Documentación oficial de la arquitectura y endpoints REST para el sistema de gestión de Minimarket Plus.",
                contact = @Contact(name = "Equipo de Desarrollo Minimarket", email = "soporteminimarket@duoc.cl")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor de Desarrollo Local")
        }
)

public class OpenApiConfig {

}