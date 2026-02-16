package com.uteq.servicios.soap;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "CalcularImpuestoResponse", namespace = "http://uteq.com/servicios/impuesto")
public class CalcularImpuestoResponse {

    private double totalConImpuesto;

    @XmlElement
    public double getTotalConImpuesto() {
        return totalConImpuesto;
    }

    public void setTotalConImpuesto(double totalConImpuesto) {
        this.totalConImpuesto = totalConImpuesto;
    }
}
