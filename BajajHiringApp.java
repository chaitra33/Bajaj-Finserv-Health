package com.example.bajaj;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@SpringBootApplication
public class BajajHiringApp implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajHiringApp.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate Webhook
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> request = Map.of(
                "name", "V.Sai Chaitra",
                "regNo", "22BCE9228", // <-- Replace with your actual regNo
                "email", "vugguchaitra@gmail.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(request, headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(generateUrl, HttpMethod.POST, requestEntity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> body = response.getBody();
            String webhookUrl = (String) body.get("webhook");
            String accessToken = (String) body.get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            // Step 2: Decide SQL query
            String regNo = request.get("regNo");
            int lastTwoDigits = Integer.parseInt(regNo.replaceAll("\\D+", "")) % 100;

            String sqlQuery;
            if (lastTwoDigits % 2 == 1) {
                // Odd → Question 1 SQL
                sqlQuery = "SELECT customer_id, COUNT(order_id) AS total_orders FROM orders GROUP BY customer_id HAVING COUNT(order_id) > 5;";
            } else {
                // Even → Question 2 SQL
                sqlQuery = "SELECT product_id, SUM(quantity) AS total_sold FROM order_items GROUP BY product_id ORDER BY total_sold DESC LIMIT 1;";
            }

            // Step 3: Submit SQL query
            Map<String, String> submission = Map.of("finalQuery", sqlQuery);

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.setBearerAuth(accessToken);

            HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submission, submitHeaders);

            ResponseEntity<String> submitResponse =
                    restTemplate.exchange(webhookUrl, HttpMethod.POST, submitEntity, String.class);

            System.out.println("Submission Response: " + submitResponse.getBody());
        } else {
            System.err.println("Failed to generate webhook. Status: " + response.getStatusCode());
        }
    }
}
