package com.luxeretail.shared.infrastructure.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.luxeretail.shared.application.EmployeeDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public final class HttpEmployeeDirectory implements EmployeeDirectory {
    private final RestClient client;
    private final ServiceTokenProvider tokens;

    @org.springframework.beans.factory.annotation.Autowired
    public HttpEmployeeDirectory(@Value("${app.user-service.base-url:http://localhost:8081}") String baseUrl,
                                 ServiceTokenProvider tokens) {
        this.tokens = tokens;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(5000);
        client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /** Visible for tests that supply a fixed token. */
    public HttpEmployeeDirectory(String baseUrl, String token) {
        this(baseUrl, ServiceTokenProvider.fixed(token));
    }

    @Override
    public void requireActive(String employeeId) {
        if (!tokens.configured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User service credentials are not configured");
        }
        try {
            var employee = client.get().uri("/api/users/employees/{id}", employeeId)
                    .headers(headers -> headers.setBearerAuth(tokens.token())).retrieve().body(Employee.class);
            if (employee == null || !employeeId.equals(employee.employeeId()) || employee.employmentStatus() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "User service returned an invalid employee response");
            }
            if (!"ACTIVE".equals(employee.employmentStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Creator employee is not active");
            }
        } catch (HttpClientErrorException.NotFound missing) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Creator employee does not exist");
        } catch (RestClientException | IllegalStateException unavailable) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User service is unavailable or service authentication failed");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Employee(String employeeId, String employmentStatus) {}
}
