package com.transaccion.fintech.config;

import io.r2dbc.spi.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.r2dbc.connection.init.ConnectionFactoryInitializer;
import org.springframework.r2dbc.connection.init.ResourceDatabasePopulator;

/**
 * CONFIGURACIÓN R2DBC - Configuración Reactiva para Base de Datos
 * 
 * Esta clase configura el acceso reactivo a bases de datos usando R2DBC
 * (Reactive Relational Database Connectivity), que es la alternativa reactiva
 * a JDBC para aplicaciones Spring WebFlux.
 * 
 * @Configuration → Indica que esta clase contiene configuraciones de beans
 *                Spring
 * @EnableR2dbcRepositories → Habilita los repositorios reactivos R2DBC
 * 
 *                          Principales responsabilidades:
 *                          1. Configurar la inicialización de la base de datos
 *                          2. Ejecutar scripts SQL al iniciar la aplicación
 *                          3. Habilitar el soporte para repositorios reactivos
 */
@Configuration
@EnableR2dbcRepositories(basePackages = "com.sofka.fintech.repository")
public class R2DBCConfig {

    /**
     * BEAN: ConnectionFactoryInitializer
     * 
     * Este bean se encarga de inicializar la base de datos cuando la aplicación
     * arranca.
     * Es el equivalente reactivo del DataSourceInitializer en aplicaciones
     * tradicionales.
     * 
     * Responsabilidades:
     * - Ejecutar scripts de esquema (DDL: CREATE TABLE, etc.)
     * - Ejecutar scripts de datos iniciales (DML: INSERT, etc.)
     * - Configurar la estructura inicial de la base de datos
     * 
     * @param connectionFactory → Proporcionado automáticamente por Spring Boot
     *                          a partir de la configuración en
     *                          application.properties
     * @return ConnectionFactoryInitializer configurado para inicializar la BD
     */
    @Bean
    public ConnectionFactoryInitializer initializer(ConnectionFactory connectionFactory) {
        // 1. Crear el inicializador
        ConnectionFactoryInitializer initializer = new ConnectionFactoryInitializer();

        // 2. Asignar el ConnectionFactory (configuración de conexión a BD)
        initializer.setConnectionFactory(connectionFactory);

        // 3. Configurar el populador de base de datos
        // ResourceDatabasePopulator se encarga de ejecutar scripts SQL
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();

        // 4. Añadir scripts SQL a ejecutar en orden:

        // a) Script de esquema: Define la estructura de la base de datos
        // Ubicación: src/main/resources/schema.sql
        // Contenido típico: CREATE TABLE, ALTER TABLE, índices, etc.
        populator.addScript(new ClassPathResource("schema.sql"));

        // b) Script de datos: Inserta datos iniciales (OPCIONAL)
        // Ubicación: src/main/resources/data.sql
        // Contenido típico: INSERT INTO, datos de prueba, configuraciones iniciales
        // NOTA: Solo usar en desarrollo, no en producción con datos reales
        populator.addScript(new ClassPathResource("data.sql")); // Opcional

        // 5. Asignar el populador al inicializador
        initializer.setDatabasePopulator(populator);

        // 6. Retornar el bean configurado
        return initializer;
    }
}