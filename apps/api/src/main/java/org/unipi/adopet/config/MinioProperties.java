package org.unipi.adopet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds the adopet.minio.* settings. */
@ConfigurationProperties("adopet.minio")
public record MinioProperties(String endpoint, String accessKey, String secretKey, String bucket, String publicUrl) {
}
