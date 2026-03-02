package com.growup.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SpacesService {

    private final S3Client s3Client;

    @Value("${spaces.bucket}")
    private String bucket;

    @Value("${spaces.endpoint}")
    private String endpoint;

    public SpacesService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /* =====================================================
       📤 UPLOAD FILE
    ===================================================== */
    public void upload(String key,
                       InputStream inputStream,
                       long contentLength,
                       String contentType) {

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .acl(ObjectCannedACL.PUBLIC_READ)
                .build();

        s3Client.putObject(
                request,
                RequestBody.fromInputStream(inputStream, contentLength)
        );
    }

    /* =====================================================
       🗑 DELETE FILE
    ===================================================== */
    public void delete(String key) {

        s3Client.deleteObject(
                DeleteObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .build()
        );
    }

    /* =====================================================
       📂 LIST OBJECTS BY PREFIX
       Used for Gallery Retrieval
    ===================================================== */
    public List<String> listObjects(String prefix) {

        ListObjectsV2Request request = ListObjectsV2Request.builder()
                .bucket(bucket)
                .prefix(prefix)
                .build();

        ListObjectsV2Response response =
                s3Client.listObjectsV2(request);

        return response.contents()
                .stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
    }

    /* =====================================================
       🔗 GENERATE PUBLIC URL
       IMPORTANT FIX:
       Since your endpoint is already:
       https://growup.sgp1.digitaloceanspaces.com
       We ONLY append the key.
    ===================================================== */
    public String generatePublicUrl(String key) {

        return endpoint + "/" + key;
    }
}