package com.cfs.flowPay.kafka;

import com.cfs.flowPay.common.Ids;
import com.cfs.flowPay.merchant.Merchant;
import com.cfs.flowPay.merchant.MerchantRepository;
import com.cfs.flowPay.webhook.Webhook;
import com.cfs.flowPay.webhook.WebhookRepository;

import java.time.Instant;

public class EventConsumerService {

    private final EventRepository events;
    private final WebhookRepository webhooks;
    private final MerchantRepository merchants;

    public EventConsumerService(EventRepository repo, WebhookRepository webhooks, MerchantRepository merchants) {
        this.events = repo;
        this.webhooks = webhooks;
        this.merchants = merchants;
    }

    public void consume(String id){
        Event e = events.lockById(id).orElseThrow();
        if(e.consumedAtl!=null) return;
        Merchant m= merchants.findById(e.merchantId).orElseThrow();
        Webhook w = new Webhook();
        w.id= Ids.next("wh");
        w.eventId= e.id;
        w.merchantId= m.id;
        w.url= m.webhookUrl;

        if(w.url == null || w.url.isBlank()){
            w.status = "SKIPPED";
            w.lastError="No webhook url configured";
        }
        webhooks.save(w);
        e.consumedAtl= Instant.now();
    }

}
