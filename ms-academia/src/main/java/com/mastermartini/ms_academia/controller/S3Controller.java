package com.mastermartini.ms_academia.controller;

import com.mastermartini.ms_academia.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/s3")
public class S3Controller {

    @Value("${aws.access-key-id:}")
    private String accessKeyId;

    @Value("${aws.secret-key:}")
    private String secretKey;

    @Value("${aws.session-token:}")
    private String sessionToken;

    @Value("${aws.region:us-east-1}")
    private String region;

    @Value("${aws.s3.bucket:master-martini-videos-2026}")
    private String bucket;

    private AwsCredentialsProvider resolveCredentialsProvider() {
        if (!accessKeyId.isBlank() && !secretKey.isBlank() && !sessionToken.isBlank()) {
            return StaticCredentialsProvider.create(
                    AwsSessionCredentials.create(accessKeyId, secretKey, sessionToken));
        } else if (!accessKeyId.isBlank() && !secretKey.isBlank()) {
            return StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretKey));
        }
        return DefaultCredentialsProvider.create();
    }

    @GetMapping("/presigned-url")
    public ResponseEntity<Object> generarUrlSubida(
            @RequestParam String fileName,
            @RequestParam(defaultValue = "video/mp4") String contentType) {
        try (S3Presigner presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(resolveCredentialsProvider())
                .build()) {

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(fileName)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(15))
                    .putObjectRequest(putObjectRequest)
                    .build();

            String uploadUrl = presigner.presignPutObject(presignRequest).url().toString();

            Map<String, String> payload = Map.of(
                    "fileName", fileName,
                    "uploadUrl", uploadUrl);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "URL de subida generada", payload, null));
        }
    }

    @GetMapping("/view-url")
    public ResponseEntity<Object> generarUrlLectura(@RequestParam String fileName) {
        try (S3Presigner presigner = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(resolveCredentialsProvider())
                .build()) {

            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(fileName)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofHours(2))
                    .getObjectRequest(getObjectRequest)
                    .build();

            String viewUrl = presigner.presignGetObject(presignRequest).url().toString();

            Map<String, String> payload = Map.of(
                    "fileName", fileName,
                    "viewUrl", viewUrl);

            return ResponseEntity.ok(
                    new ApiResponse<>(true, "URL de lectura generada", payload, null));
        }
    }
}