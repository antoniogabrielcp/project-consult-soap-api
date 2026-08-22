package org.example.controller;

import org.example.client.SoapClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SoapController {
    private final SoapClient soapClient;

    public SoapController(SoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @GetMapping("/api/v1/temperature/fahrenheit")
    public String getFahrenheit(@RequestParam String celsius) {
        return soapClient.convertCelsiusToFahrenheit(celsius);
    }

    @GetMapping("/api/v1/temperature/celsius")
    public String getCelsius(@RequestParam String fahrenheit) {
        return soapClient.convertFahrenheitToCelsius(fahrenheit);
    }
}
