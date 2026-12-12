package com.cfs.flowPay.webhook;

import com.cfs.flowPay.kafka.Event;
import com.cfs.flowPay.kafka.EventRepository;
import com.cfs.flowPay.merchant.Merchant;
import com.cfs.flowPay.merchant.MerchantRepository;
import com.cfs.flowPay.merchant.MerchantService;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class WebhookService {

    private  final EventRepository events;
    private final WebhookRepository repo;
    private final MerchantRepository merchants;
    private final MerchantService merchantService;
    private final HttpClient http =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();

    public WebhookService(EventRepository events, WebhookRepository repo, MerchantRepository merchants, MerchantService merchantService) {
        this.events = events;
        this.repo = repo;
        this.merchants = merchants;
        this.merchantService = merchantService;
    }

    public static String sign(String secret , String payload){
        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        }catch (Exception e){
            throw new IllegalStateException(e);
        }
    }

    public void deliver(String id){
        Webhook w = repo.lockById(id).orElseThrow();
        if(!w.status.equals("PENDING") || w.nextAttempt.isAfter(Instant.now())) return;
        Event e = events.findById(w.eventId).orElseThrow();
        Merchant m = merchants.findById(w.merchantId).orElseThrow();
        w.attempts++;
        try{
            merchantService.validate(w.url);
            HttpRequest request = HttpRequest.newBuilder(URI.create(3))
                    .header("Context-Type", "application/json")
                    .header("X-FlowPay-Event" , e.id)
                    .header("X_FlowPay-Signature", sign(m.webhookSecret, e.payload))
                    .POST(HttpRequest.BodyPublishers.ofString(e.payload))
                    .build();
            
        }
    }

}
