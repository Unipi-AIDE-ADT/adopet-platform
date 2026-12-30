package org.unipi.adopet.repository.storage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.unipi.adopet.config.MinioProperties;
import org.unipi.adopet.service.exception.BadRequestException;

/** Photo files in MinIO, public to read. MongoDB keeps only the object keys. */
@Slf4j
@Component
@RequiredArgsConstructor
public class PhotoStorage {

    /** Allowed types and their file extension. Not SVG: it can contain scripts. */
    private static final Map<String, String> EXTENSIONS =
            Map.of("image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");

    /** Everyone may download a photo whose name they know. Nothing else is public. */
    private static final String PUBLIC_READ = """
            {
              "Version": "2012-10-17",
              "Statement": [{
                "Effect": "Allow",
                "Principal": {"AWS": ["*"]},
                "Action": ["s3:GetObject"],
                "Resource": ["arn:aws:s3:::%s/*"]
              }]
            }
            """;

    private final MinioClient minio;
    private final MinioProperties properties;

    @EventListener(ApplicationReadyEvent.class)
    public void prepareBucket() throws MinioException {
        String bucket = properties.bucket();
        if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            log.info("Photo bucket created: {}", bucket);
        }
        minio.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucket).config(PUBLIC_READ.formatted(bucket)).build());
        log.info("Photo bucket ready: {}", bucket);
    }

    /** Stores the file and returns its object key. */
    public String upload(String shelterId, String animalId, MultipartFile file) {
        String type = file.getContentType();
        if (type == null || !EXTENSIONS.containsKey(type)) {
            throw new BadRequestException("Only JPEG, PNG and WebP images can be uploaded");
        }
        String key = "animals/%s/%s/%s.%s".formatted(shelterId, animalId, UUID.randomUUID(), EXTENSIONS.get(type));
        try (InputStream in = file.getInputStream()) {
            minio.putObject(PutObjectArgs.builder()
                    .bucket(properties.bucket())
                    .object(key)
                    .stream(in, file.getSize(), null)
                    .contentType(type)
                    .build());
            return key;
        } catch (IOException | MinioException e) {
            throw new IllegalStateException("Photo upload failed", e);
        }
    }

    /** The permanent public link of a photo. */
    public String url(String key) {
        return properties.publicUrl() + "/" + key;
    }

    public void delete(String key) {
        try {
            minio.removeObject(RemoveObjectArgs.builder().bucket(properties.bucket()).object(key).build());
        } catch (MinioException e) {
            throw new IllegalStateException("Photo delete failed", e);
        }
    }
}
