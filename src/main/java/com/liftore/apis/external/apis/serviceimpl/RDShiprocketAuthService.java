package com.liftore.apis.external.apis.serviceimpl;

import com.liftore.apis.enums.RDAPIServiceType;
import com.liftore.apis.enums.RDDeliveryServiceName;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.external.apis.dto.RDAPIAuthRequestBody;
import com.liftore.apis.external.apis.dto.RDAPIAuthResponseBody;
import com.liftore.apis.external.apis.entity.RDAPIRecordService;
import com.liftore.apis.external.apis.repository.RDAPIAuthRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
public class RDShiprocketAuthService {
    private final String BASE_URL = "https://apiv2.shiprocket.in";
    private final WebClient webClient;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final RDAPIAuthRecordRepository apiAuthRecordRepository;

    public RDShiprocketAuthService(WebClient webClient, RDAPIAuthRecordRepository apiAuthRecordRepository) {
        this.webClient = webClient;
        this.apiAuthRecordRepository = apiAuthRecordRepository;
    }


    public String refreshToken(String URL, RDDeliveryServiceName serviceName, RDAPIServiceType type, RDAPIRecordService apiRecordService) {
        RDAPIAuthRequestBody authRequestBody = new RDAPIAuthRequestBody();
        authRequestBody.setEmail("apis@shopperce.ai");
        authRequestBody.setPassword("L8#xqLQtnPL@SJB");
        RDAPIAuthResponseBody apiRecordServiceDto = webClient.post()
                .uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(authRequestBody), RDAPIAuthRequestBody.class)
                .retrieve()
                .bodyToMono(RDAPIAuthResponseBody.class)
                .block();
        if (apiRecordServiceDto != null) {
            String createdAtString = apiRecordServiceDto.getCreatedAt();

            LocalDateTime createdAt = LocalDateTime.parse(createdAtString, FORMATTER);
            Instant createdAtInstant = createdAt.toInstant(ZoneOffset.UTC);
            Instant expiresAt = createdAtInstant.plus(10, ChronoUnit.DAYS);

            if (apiRecordService == null) {
                apiRecordService = new RDAPIRecordService();
            }
            apiRecordService.setExpiresAt(expiresAt);
            apiRecordService.setServiceName(serviceName);
            apiRecordService.setDomainURL(URL);
            apiRecordService.setType(type);
            apiRecordService.setToken(apiRecordServiceDto.getToken());
            apiRecordService.setEmail(apiRecordServiceDto.getEmail());
            apiRecordService.setPassword(authRequestBody.getPassword());
            apiRecordService.setFirstName(apiRecordServiceDto.getFirstName());
            apiRecordService.setLastName(apiRecordServiceDto.getLastName());
            apiAuthRecordRepository.save(apiRecordService);
            return apiRecordService.getToken();
        }
        throw new RDBaseException("Unable to Generate Token !", HttpStatus.BAD_REQUEST.value());
    }

    public String getAccessToken(RDDeliveryServiceName serviceName, RDAPIServiceType type) {
        RDAPIRecordService apiRecordService = apiAuthRecordRepository.findByServiceNameAndType(serviceName, type);

        String URL = BASE_URL + "/v1/external/auth/login";
        if (apiRecordService != null && apiRecordService.getExpiresAt().isAfter(Instant.now())) {
            return apiRecordService.getToken();
        }
        return refreshToken(URL, serviceName, type, apiRecordService);
    }
}
