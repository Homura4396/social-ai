package com.socialai.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
public class ImageGenerationController {

    @Value("${huggingface.api.key}")
    private String hfApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String HF_URL =
            "https://router.huggingface.co/hf-inference/models/stabilityai/stable-diffusion-xl-base-1.0";

    @PostMapping("/generate-image")
    public ResponseEntity<byte[]> generateImage(@RequestBody Map<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + hfApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "image/png");

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<byte[]> hfResponse = restTemplate.exchange(
                    HF_URL, HttpMethod.POST, request, byte[].class);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(hfResponse.getBody());
        } catch (HttpStatusCodeException e) {
            String errorBody = e.getResponseBodyAsString();
            System.err.println("HuggingFace error " + e.getStatusCode() + ": " + errorBody);
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(errorBody.getBytes());
        }
    }
}
