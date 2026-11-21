package com.hospital.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;

// Nager.Date resmî tatil servisi (https://date.nager.at)
@Component
public class NagerDateClient {

    private static final Logger log = LoggerFactory.getLogger(NagerDateClient.class);

    // JSON'daki alanlardan sadece ihtiyacımız olanlar
    public record PublicHoliday(LocalDate date, String localName, String name) {
    }

    private final RestClient restClient;
    private final String countryCode;

    public NagerDateClient(RestClient.Builder builder,
                           @Value("${nager.base-url}") String baseUrl,
                           @Value("${nager.country-code}") String countryCode) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.countryCode = countryCode;
    }

    // Servise ulaşılamazsa boş liste döner, randevu sistemi çalışmaya devam eder
    public List<PublicHoliday> fetchPublicHolidays(int year) {
        try {
            List<PublicHoliday> result = restClient.get()
                    .uri("/PublicHolidays/{year}/{country}", year, countryCode)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {
                    });
            log.info("Nager.Date: {} yılı için {} tatil alındı", year, result == null ? 0 : result.size());
            return result == null ? List.of() : result;
        } catch (RestClientException ex) {
            log.warn("Nager.Date servisine ulaşılamadı ({}): {}", year, ex.getMessage());
            return List.of();
        }
    }
}
