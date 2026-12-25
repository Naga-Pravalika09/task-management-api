package com.example.task_management.service;

import com.example.task_management.dto.MockEmailRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class MockEmailHttpClient {
    private final String baseUrl; private final ObjectMapper mapper;
    public MockEmailHttpClient(@Value("${app.email.mock.base-url}") String baseUrl, ObjectMapper mapper) { this.baseUrl=baseUrl; this.mapper=mapper; }
    public void send(String key, String recipient, String subject, String body) {
        try (var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()) {
            String json=mapper.writeValueAsString(new MockEmailRequestDTO(recipient,subject,body));
            var request=HttpRequest.newBuilder(URI.create(baseUrl+"/mock/email")).timeout(Duration.ofSeconds(30)).header("Content-Type","application/json").header("Idempotency-Key",key).POST(HttpRequest.BodyPublishers.ofString(json)).build();
            var response=client.send(request,HttpResponse.BodyHandlers.discarding());
            if (!isSuccessfulStatus(response.statusCode())) throw new IllegalStateException("Mock email provider returned status "+response.statusCode());
        } catch (InterruptedException ex) { Thread.currentThread().interrupt(); throw new IllegalStateException("Mock email request interrupted."); }
        catch (java.io.IOException ex) { throw new IllegalStateException("Mock email request failed."); }
    }
    static boolean isSuccessfulStatus(int status) { return status >= 200 && status < 300; }
}
