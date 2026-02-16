package com.uteq.servicios.service;

import com.uteq.servicios.config.HerokuProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class HerokuService {

    private final WebClient client;

    public HerokuService(HerokuProperties herokuProperties) {
        this.client = WebClient.builder()
                .baseUrl(herokuProperties.getBase())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + herokuProperties.getToken())
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.heroku+json; version=3")
                .build();
    }

    public Object getAccount() {
        return client.get().uri("/account")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }

    public Object listApps() {
        return client.get().uri("/apps")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }

    public Object listRegions() {
        return client.get().uri("/regions")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }

    public Object listDynoSizes() {
        return client.get().uri("/dyno-sizes")
                .retrieve()
                .bodyToMono(Object.class)
                .block();
    }

    // “Simulación de despliegue”: armamos un resumen bonito con varias llamadas
    public Map<String, Object> deploymentSummary() {
        Object account = getAccount();
        Object apps = listApps();
        Object regions = listRegions();
        Object dynoSizes = listDynoSizes();

        return Map.of(
                "account", account,
                "apps", apps,
                "regions", regions,
                "dynoSizes", dynoSizes,
                "note", "No se crean apps reales porque Heroku requiere método de pago. Se consulta metadata de despliegue vía Platform API."
        );
    }
}
