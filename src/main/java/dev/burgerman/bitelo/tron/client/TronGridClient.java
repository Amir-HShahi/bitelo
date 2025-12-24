package dev.burgerman.bitelo.tron.client;

import java.util.Collections;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TronGridClient implements BlockChainNode {

    @Value("${TRON_GRID_API_BASE_URL}")
    private String baseUrl;

    @Value("${TRON_GRID_API_KEY:}")
    private String apiKey;

    private final RestTemplate restTemplate;

    @Override
    public <T> T get(String endpoint, Class<T> responseType) {
        return get(endpoint, Collections.emptyMap(), responseType);
    }

    @Override
    public <T> T get(String endpoint, Map<String, String> params, Class<T> responseType) {
        try {
            String url = buildUrl(endpoint, params);
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            log.debug("GET request to: {}", url);
            ResponseEntity<T> response = restTemplate.exchange(url, HttpMethod.GET, entity, responseType);

            return response.getBody();
        } catch (Exception e) {
            log.error("Error calling TronGrid GET {}: {}", endpoint, e.getMessage());
            throw new DomainException("TronGrid API call failed", DomainErrorType.BLOCKCHAIN_NODE_ERROR);
        }
    }

    @Override
    public <T> T post(String endpoint, Object request, Class<T> responseType) {
        try {
            String url = baseUrl + endpoint;
            HttpHeaders headers = createHeaders();
            HttpEntity<Object> entity = new HttpEntity<>(request, headers);

            log.debug("POST request to: {}", url);
            ResponseEntity<T> response = restTemplate.postForEntity(url, entity, responseType);

            return response.getBody();
        } catch (Exception e) {
            log.error("Error calling TronGrid POST {}: {}", endpoint, e.getMessage());
            throw new DomainException("TronGrid API call failed", DomainErrorType.BLOCKCHAIN_NODE_ERROR);
        }
    }

    private String buildUrl(String endpoint, Map<String, String> params) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + endpoint);
        params.forEach(builder::queryParam);
        return builder.toUriString();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            headers.set("TRON-PRO-API-KEY", apiKey.trim());
        } else {
            log.debug("No TronGrid API key configured; requests may be rate-limited or rejected.");
        }
        return headers;
    }
}