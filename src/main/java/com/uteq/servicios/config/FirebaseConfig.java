package com.uteq.servicios.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.database.FirebaseDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import jakarta.annotation.PostConstruct;
import java.io.IOException;

@Configuration
public class FirebaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);

    private final FirebaseProperties firebaseProperties;

    public FirebaseConfig(FirebaseProperties firebaseProperties) {
        this.firebaseProperties = firebaseProperties;
    }

    @PostConstruct
    public void initialize() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                logger.info("Inicializando Firebase App...");
                String keyPath = firebaseProperties.getKeyPath();
                String databaseUrl = firebaseProperties.getRtdb().getBaseUrl();

                logger.info("Usando Service Account Key desde: {}", keyPath);
                logger.info("Usando Database URL: {}", databaseUrl);

                FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(new ClassPathResource(keyPath).getInputStream()))
                    .setDatabaseUrl(databaseUrl)
                    .build();

                FirebaseApp.initializeApp(options);
                logger.info("Firebase App inicializada correctamente!");
            } else {
                logger.info("Firebase App ya está inicializada.");
            }
        } catch (IOException e) {
            logger.error("Error al inicializar Firebase App", e);
        }
    }

    @Bean
    public FirebaseDatabase firebaseDatabase() {
        return FirebaseDatabase.getInstance();
    }
}
