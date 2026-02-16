package com.uteq.servicios.soap;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;

@Endpoint
public class ImpuestoEndpoint {

    private static final String NAMESPACE_URI = "http://uteq.com/servicios/impuesto";

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "CalcularImpuestoRequest")
    @ResponsePayload
    public CalcularImpuestoResponse calcularImpuesto(@RequestPayload CalcularImpuestoRequest request) {

        double monto = request.getMonto();
        double total = monto * 1.12;

        CalcularImpuestoResponse response = new CalcularImpuestoResponse();
        response.setTotalConImpuesto(total);

        return response;
    }
}
