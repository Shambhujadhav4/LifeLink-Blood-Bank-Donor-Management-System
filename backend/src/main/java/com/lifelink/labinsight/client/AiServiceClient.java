package com.lifelink.labinsight.client;

import com.lifelink.common.exception.AiServiceException;
import com.lifelink.labinsight.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AiServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AiServiceClient.class);

    private final RestClient restClient;
    private final String apiKey;

    public AiServiceClient(
            @Value("${app.ai-service.url:http://localhost:8001}") String aiServiceUrl,
            @Value("${app.ai-service.api-key:lifelink-internal-ai-service-key-secure}") String apiKey) {
        this.restClient = RestClient.builder().baseUrl(aiServiceUrl).build();
        this.apiKey = apiKey;
    }

    public AiExtractionResponseDto extractReport(MultipartFile file, String patientId) {
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", file.getResource());
            if (patientId != null) {
                body.add("patient_id", patientId);
            }

            return restClient.post()
                    .uri("/internal/v1/extract")
                    .header("X-Internal-API-Key", apiKey)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(AiExtractionResponseDto.class);
        } catch (Exception e) {
            log.error("AI service laboratory report extraction failed: {}", e.getMessage(), e);
            throw new AiServiceException("Failed to extract data from laboratory report via AI service: " + e.getMessage(), e);
        }
    }

    public AiComparisonResponseDto compareReports(AiComparisonRequestDto request) {
        try {
            return restClient.post()
                    .uri("/internal/v1/compare")
                    .header("X-Internal-API-Key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(AiComparisonResponseDto.class);
        } catch (Exception e) {
            log.error("AI service cross-laboratory report comparison failed: {}", e.getMessage(), e);
            throw new AiServiceException("Failed to compare laboratory reports via AI service: " + e.getMessage(), e);
        }
    }

    public AiAnalysisResponseDto analyzeReport(AiAnalysisRequestDto request) {
        try {
            return restClient.post()
                    .uri("/internal/v1/analyze")
                    .header("X-Internal-API-Key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(AiAnalysisResponseDto.class);
        } catch (Exception e) {
            log.error("AI service laboratory report analysis failed: {}", e.getMessage(), e);
            throw new AiServiceException("Failed to analyze laboratory report via AI service: " + e.getMessage(), e);
        }
    }

    public boolean isHealthy() {
        try {
            var response = restClient.get()
                    .uri("/health")
                    .retrieve()
                    .toBodilessEntity();
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.warn("AI service health check failed: {}", e.getMessage());
            return false;
        }
    }
}
