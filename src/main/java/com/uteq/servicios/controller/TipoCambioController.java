package com.uteq.servicios.controller;

import com.uteq.servicios.external.FrankfurterClient;
import com.uteq.servicios.external.dto.FrankfurterResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tipo-cambio")
public class TipoCambioController {

    private final FrankfurterClient client;

    public TipoCambioController(FrankfurterClient client) {
        this.client = client;
    }

    @GetMapping
    public Map<String, Object> convertir(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double amount
    ) {
        // normalizamos a mayúsculas por estética
        from = from.toUpperCase();
        to = to.toUpperCase();

        FrankfurterResponse resp = client.convert(from, to, amount);

        Double convertido = (resp.getRates() != null) ? resp.getRates().get(to) : null;
        if (convertido == null) {
            throw new IllegalArgumentException("Moneda destino no soportada: " + to);
        }

        return Map.of(
                "monto", amount,
                "monedaOrigen", from,
                "monedaDestino", to,
                "convertido", convertido,
                "fechaReferencia", resp.getDate(),
                "fuente", "Frankfurter (ECB)"
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> badRequest(IllegalArgumentException ex) {
        return Map.of("error", ex.getMessage());
    }
}
