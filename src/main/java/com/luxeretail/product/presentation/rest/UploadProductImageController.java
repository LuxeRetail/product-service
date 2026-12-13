package com.luxeretail.product.presentation.rest;

import com.luxeretail.product.application.port.outbound.ProductRepository;
import com.luxeretail.product.domain.valueobject.ProductId;
import com.luxeretail.shared.application.CatalogNotFoundException;
import java.io.IOException;
import java.time.Clock;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@RestController
class UploadProductImageController {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final ProductRepository products;
    private final S3Client s3;
    private final String bucket;
    private final String publicBaseUrl;
    private final Clock clock;

    @org.springframework.beans.factory.annotation.Autowired
    UploadProductImageController(ProductRepository products, S3Client s3,
            @org.springframework.beans.factory.annotation.Value("${product.images.bucket}") String bucket,
            @org.springframework.beans.factory.annotation.Value("${product.images.public-base-url}") String publicBaseUrl) {
        this(products, s3, bucket, publicBaseUrl, Clock.systemUTC());
    }

    UploadProductImageController(ProductRepository products, S3Client s3, String bucket, String publicBaseUrl, Clock clock) {
        this.products = products;
        this.s3 = s3;
        this.bucket = bucket;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
        this.clock = clock;
    }

    @PostMapping(path = "/api/products/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Response upload(@PathVariable String id, @RequestPart("file") MultipartFile file) throws IOException {
        if (bucket.isBlank() || publicBaseUrl.isBlank()) { throw new IllegalStateException("Product image storage is not configured"); }
        if (file.isEmpty() || file.getSize() > MAX_BYTES) { throw new IllegalArgumentException("Image must be between 1 byte and 5 MB"); }
        byte[] bytes = file.getBytes();
        String type = imageType(bytes);
        if (type == null) { throw new IllegalArgumentException("Only JPEG, PNG, GIF, and WebP images are supported"); }
        var current = products.findById(new ProductId(id)).orElseThrow(() -> new CatalogNotFoundException("Product not found"));
        String key = "products/" + current.productId().value() + "/" + UUID.randomUUID();
        String url = publicBaseUrl + "/" + key;
        var next = current.withImageUrl(url, clock.instant());
        s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(type).build(), RequestBody.fromBytes(bytes));
        try {
            products.save(next, current.updatedAt());
        } catch (RuntimeException error) {
            try { s3.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build()); }
            catch (RuntimeException cleanupError) { error.addSuppressed(cleanupError); }
            throw error;
        }
        return new Response(url);
    }

    static String imageType(byte[] bytes) {
        if (bytes.length >= 3 && (bytes[0] & 255) == 0xff && (bytes[1] & 255) == 0xd8 && (bytes[2] & 255) == 0xff) return "image/jpeg";
        if (bytes.length >= 8 && (bytes[0] & 255) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4e && bytes[3] == 0x47 && bytes[4] == 0x0d && bytes[5] == 0x0a && bytes[6] == 0x1a && bytes[7] == 0x0a) return "image/png";
        if (bytes.length >= 6 && new String(bytes, 0, 6, java.nio.charset.StandardCharsets.US_ASCII).matches("GIF8[79]a")) return "image/gif";
        if (bytes.length >= 12 && new String(bytes, 0, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("RIFF") && new String(bytes, 8, 4, java.nio.charset.StandardCharsets.US_ASCII).equals("WEBP")) return "image/webp";
        return null;
    }

    record Response(String imageUrl) {}
}
