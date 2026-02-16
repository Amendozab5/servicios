package com.uteq.servicios.external;

import com.uteq.servicios.external.dto.FrankfurterResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FrankfurterClient {

    private final RestClient restClient;

    public FrankfurterClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.frankfurter.app")
                .build();
    }

    public FrankfurterResponse convert(String from, String to, double amount) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/latest")
                        .queryParam("from", from)
                        .queryParam("to", to)
                        .queryParam("amount", amount)
                        .build())
                .retrieve()
                .body(FrankfurterResponse.class);
    }
}
