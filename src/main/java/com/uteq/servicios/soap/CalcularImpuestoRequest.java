package com.uteq.servicios.soap;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "CalcularImpuestoRequest", namespace = "http://uteq.com/servicios/impuesto")
public class CalcularImpuestoRequest {

    private double monto;

    @XmlElement
    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }
}
