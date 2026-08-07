package com.rggt.pymes.billingservice.infra.storage;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.net.URI;

@Service
public class BucketStorageService {

    @Value("${storage.endpoint}")
    private String endpoint;
    @Value("${storage.access-key}")
    private String accessKey;
    @Value("${storage.secret-key}")
    private String secretKey;
    @Value("${storage.bucket-name}")
    private String bucketName;
    @Value("${storage.region}")
    private String region;

    private S3Client s3Client;

    @PostConstruct
    public void inicializar() {
        var credenciales = AwsBasicCredentials.create(accessKey, secretKey);

        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(credenciales))
                .region(Region.of(region))
                // Necesario para que el SDK de S3 funcione contra MinIO
                // (S3 real no necesita esto, pero MinIO usa un estilo de
                // URLs distinto por default -- "path-style" en vez de "virtual-hosted")
                .forcePathStyle(true)
                .build();

        crearBucketSiNoExiste();
    }

    private void crearBucketSiNoExiste() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
        }
    }

    // Sube el PDF y devuelve la key con la que quedó guardado (no una URL
    // pública directa -- en un sistema real, la descarga se serviría a
    // través de este mismo servicio, con su propio control de acceso,
    // no exponiendo el bucket directo a internet).
    public String subirPdf(String key, byte[] contenidoPdf) {
        var request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/pdf")
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(contenidoPdf));
        return key;
    }
}