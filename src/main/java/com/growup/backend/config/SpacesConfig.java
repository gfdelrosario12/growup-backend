package com.growup.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

@Configuration
public class SpacesConfig {

    @Value("${spaces.access-key}")
    private String accessKey;

    @Value("${spaces.secret-key}")
    private String secretKey;

    @Value("${spaces.region}")
    private String region;

    @Value("${spaces.endpoint}")
    private String endpoint;

    @Bean
    public S3Client s3Client() {

        AwsBasicCredentials credentials =
                AwsBasicCredentials.create(accessKey, secretKey);

        return S3Client.builder()
                .endpointOverride(URI.create(endpoint)) // your Spaces endpoint
                .region(Region.of(region))              // e.g. sgp1
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials))
                .forcePathStyle(true)                   // 🔥 REQUIRED FOR DIGITALOCEAN
                .build();
    }
}