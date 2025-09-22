package com.example.challenge;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class HiringChallengeApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(HiringChallengeApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");
        requestBody.put("regNo", "REG12347");
        requestBody.put("email", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(generateWebhookUrl, requestEntity, Map.class);

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            System.out.println("Failed to generate webhook!");
            return;
        }

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        String finalQuery = "SELECT name, salary FROM employees WHERE department_id = 10 ORDER BY salary DESC;";

        Map<String, String> finalRequest = new HashMap<>();
        finalRequest.put("finalQuery", finalQuery);

        HttpHeaders finalHeaders = new HttpHeaders();
        finalHeaders.setContentType(MediaType.APPLICATION_JSON);
        finalHeaders.set("Authorization", accessToken); 

        HttpEntity<Map<String, String>> finalEntity = new HttpEntity<>(finalRequest, finalHeaders);

        System.out.println("Submitting to webhook: " + webhookUrl);
        System.out.println("Authorization header: " + finalHeaders.getFirst(HttpHeaders.AUTHORIZATION));
        System.out.println("Request body: " + finalRequest);

        try {
            ResponseEntity<String> finalResponse = restTemplate.postForEntity(webhookUrl, finalEntity, String.class);
            System.out.println("Submission Response: " + finalResponse.getStatusCode() + " - " + finalResponse.getBody());
        } catch (Exception e) {
            System.err.println("Failed to submit final query: " + e.getMessage());
        }
    }
}
