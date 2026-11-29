package com.cfs.flowPay.merchant;

import com.cfs.flowPay.common.Ids;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

@Service
public class MerchantService {
    private final MerchantRepository repo;

    private final Set<String> allowedHosts;


    public MerchantService(MerchantRepository repo, @Value("${app.webhook-hosts}") String hosts) {
        this.repo = repo;
        this.allowedHosts = Set.of(hosts.split(","));
    }

    public static String hash(String value){
        try{
           return HexFormat.of()
                   .formatHex(MessageDigest.getInstance("SHA-256")
                           .digest(value.getBytes(StandardCharsets.UTF_8)));

        }catch(NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }

    public MerchantDtos.Registered registered(MerchantDtos.Register r){
        Merchant m= new Merchant();
        m.id = Ids.next("mer");
        m.name = r.name();
        m.email = r.email();

        String key = Ids.next("fp_test");
        m.apiKeyHash = hash(key);
    }
}
