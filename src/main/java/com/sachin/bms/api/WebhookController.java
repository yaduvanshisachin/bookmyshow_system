package com.sachin.bms.api;

import com.fasterxml.jackson.databind.*;
import com.sachin.bms.service.PaymentService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class WebhookController {
    private final PaymentService payments;
    private final ObjectMapper json;
    private final SecretKeySpec key;

    public WebhookController(PaymentService payments, ObjectMapper json,
                             @Value("${payment.webhook-secret}") String secret) {
        this.payments = payments;
        this.json = json;
        this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @PostMapping("/webhooks/payments")
    ResponseEntity<String> receive(@RequestBody byte[] body, @RequestHeader("X-Signature") String signature)
            throws IOException, GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(key);
        byte[] expected = HexFormat.of().formatHex(mac.doFinal(body)).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        JsonNode node = json.readTree(body);
        String status = node.path("status").asText();
        if (!status.equals("SUCCESS") && !status.equals("FAILED")) {
            return ResponseEntity.badRequest().body("Unknown status");
        }
        return ResponseEntity.ok(payments.handle(node.path("paymentId").asText(), status.equals("SUCCESS")).name());
    }
}
