package org.unipi.adopet.repository.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.unipi.adopet.service.exception.BadRequestException;

@SpringBootTest
class PhotoStorageTest {

    @Autowired
    private PhotoStorage photoStorage;

    @Test
    void everyoneCanOpenAPhotoButNotListThem() throws Exception {
        byte[] bytes = new byte[] {(byte) 0x89, 'P', 'N', 'G'};
        String key = photoStorage.upload("TEST-S1", "TEST-A1",
                new MockMultipartFile("file", "a.png", "image/png", bytes));
        assertThat(key).startsWith("animals/TEST-S1/TEST-A1/").endsWith(".png");
        try {
            String url = photoStorage.url(key);
            HttpResponse<byte[]> photo = get(url);
            assertThat(photo.statusCode()).isEqualTo(200);
            assertThat(photo.body()).isEqualTo(bytes);
            assertThat(get(url.substring(0, url.length() - key.length())).statusCode()).isEqualTo(403);
        } finally {
            photoStorage.delete(key);
        }
    }

    @Test
    void refusesOtherFileTypes() {
        for (String type : List.of("text/plain", "image/svg+xml")) {
            assertThatThrownBy(() -> photoStorage.upload("TEST-S1", "TEST-A1",
                    new MockMultipartFile("file", "a", type, new byte[] {1})))
                    .isInstanceOf(BadRequestException.class);
        }
    }

    private static HttpResponse<byte[]> get(String url) throws Exception {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofByteArray());
    }
}
