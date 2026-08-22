package org.example.client;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.net.HttpURLConnection;

@Component
public class SoapClient  {

    private final RestClient restClient;

    public SoapClient() {
        // Fábrica customizada para forçar o Java a seguir redirecionamentos nativamente (caso a rede exija)
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(true); // Força a JVM a seguir o 301 se necessário
            }
        };

        // Força a URL raiz limpa e segura
        this.restClient = RestClient.builder()
                .baseUrl("https://www.w3schools.com")
                .requestFactory(requestFactory)
                .build();
    }

    public String convertCelsiusToFahrenheit(String celsius) {
        String formBody = "Celsius=" + celsius;

        try {
            // Nota de arquitetura: A inclusão do caminho completo com HTTPS evita o gatilho 301 do IIS
            String xmlResponse = restClient.post()
                    .uri("/xml/tempconvert.asmx/CelsiusToFahrenheit")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .body(formBody)
                    .retrieve()
                    .body(String.class);

            return extractPureXmlResult(xmlResponse);

        } catch (Exception e) {
            return "Erro crítico de rede: " + e.getMessage();
        }
    }

    public String convertFahrenheitToCelsius(String fahrenheit) {
        String formBody = "Fahrenheit=" + fahrenheit;

        try {
            // Nota de arquitetura: A inclusão do caminho completo com HTTPS evita o gatilho 301 do IIS
            String xmlResponse = restClient.post()
                    .uri("/xml/tempconvert.asmx/FahrenheitToCelsius")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .body(formBody)
                    .retrieve()
                    .body(String.class);

            return extractPureXmlResult(xmlResponse);

        } catch (Exception e) {
            return "Erro crítico de rede: " + e.getMessage();
        }
    }

    private String extractPureXmlResult(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xml)));

            String result = doc.getDocumentElement().getTextContent();

            if (result == null || result.trim().isEmpty()) {
                return "O servidor retornou uma resposta em branco.";
            }

            return result.trim();

        } catch (Exception e) {
            return "Erro ao extrair dados do XML puro: " + e.getMessage();
        }
    }
}
