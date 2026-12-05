package cart.service.CartServiceApp.PaymentService.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class RazorpayClientService {

    @Getter
    @Value("${razorpay.key-id:}")
    private String keyId;

    @Value("${razorpay.key-secret:}")
    private String keySecret;

    @Value("${razorpay.webhook-secret:}")
    private String webhookSecret;

    @Value("${razorpay.base-url:https://api.razorpay.com/v1}")
    private String baseUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public boolean isConfigured() {
        return keyId != null && !keyId.isBlank() && keySecret != null && !keySecret.isBlank();
    }

    /**
     * Creates a Razorpay order and returns the Razorpay order JSON node (including "id").
     */
    public JsonNode createRazorpayOrder(BigDecimal amountInRupees, String currency, String receipt) {
        validateCredentials();
        try {
            long amountInPaise = amountInRupees.multiply(BigDecimal.valueOf(100)).longValueExact();
            Map<String, Object> body = new HashMap<>();
            body.put("amount", amountInPaise);
            body.put("currency", currency != null ? currency : "INR");
            body.put("receipt", receipt);
            body.put("payment_capture", 1);

            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/orders"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", basicAuthHeader())
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Razorpay order creation failed (" + response.statusCode() + "): " + response.body());
            }
            return objectMapper.readTree(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
        }
    }

    /**
     * Fetches payments associated with a Razorpay order ID for polling.
     */
    public JsonNode fetchOrderPayments(String razorpayOrderId) {
        validateCredentials();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/orders/" + razorpayOrderId + "/payments"))
                    .header("Authorization", basicAuthHeader())
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Razorpay order payments fetch failed (" + response.statusCode() + "): " + response.body());
            }
            return objectMapper.readTree(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Razorpay order payments: " + e.getMessage(), e);
        }
    }

    /**
     * Fetches a single Razorpay payment by payment ID.
     */
    public JsonNode fetchPayment(String razorpayPaymentId) {
        validateCredentials();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/payments/" + razorpayPaymentId))
                    .header("Authorization", basicAuthHeader())
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Razorpay payment fetch failed (" + response.statusCode() + "): " + response.body());
            }
            return objectMapper.readTree(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Razorpay payment: " + e.getMessage(), e);
        }
    }

    /**
     * Initiates a refund on Razorpay for a captured payment.
     */
    public JsonNode createRefund(String razorpayPaymentId, BigDecimal refundAmountInRupees, String reason) {
        validateCredentials();
        try {
            long amountInPaise = refundAmountInRupees.multiply(BigDecimal.valueOf(100)).longValueExact();
            Map<String, Object> body = new HashMap<>();
            body.put("amount", amountInPaise);
            if (reason != null && !reason.isBlank()) {
                body.put("notes", Map.of("reason", reason));
            }

            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/payments/" + razorpayPaymentId + "/refund"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", basicAuthHeader())
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Razorpay refund failed (" + response.statusCode() + "): " + response.body());
            }
            return objectMapper.readTree(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay refund: " + e.getMessage(), e);
        }
    }

    /**
     * Verifies Razorpay checkout signature: HmacSHA256(razorpayOrderId + "|" + razorpayPaymentId, keySecret).
     */
    public boolean verifyPaymentSignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
            return false;
        }
        validateCredentials();
        String payload = razorpayOrderId + "|" + razorpayPaymentId;
        String expectedSignature = hmacSha256Hex(payload, keySecret);
        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                razorpaySignature.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Verifies Razorpay webhook signature using razorpay.webhook-secret.
     */
    public boolean verifyWebhookSignature(String rawPayload, String webhookSignature) {
        if (rawPayload == null || webhookSignature == null || webhookSecret == null || webhookSecret.isBlank()) {
            return false;
        }
        String expectedSignature = hmacSha256Hex(rawPayload, webhookSecret);
        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                webhookSignature.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute HMAC-SHA256 signature", e);
        }
    }

    private String basicAuthHeader() {
        String credentials = keyId + ":" + keySecret;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private void validateCredentials() {
        if (!isConfigured()) {
            throw new IllegalStateException("Razorpay credentials (razorpay.key-id and razorpay.key-secret) are not configured");
        }
    }
}

