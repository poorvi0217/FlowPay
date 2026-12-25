package com.cfs.flowPay.settlement;

import com.cfs.flowPay.common.ApiException;
import com.cfs.flowPay.common.Idempotency;
import com.cfs.flowPay.common.Ids;
import com.cfs.flowPay.merchant.Merchant;
import com.cfs.flowPay.merchant.MerchantService;
import com.cfs.flowPay.transaction.LedgerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository repo;
    private final MerchantService merchants;
    private final LedgerService ledger;

    public SettlementService(SettlementRepository repo, MerchantService merchant, MerchantService merchants, LedgerService ledger) {
        this.repo = repo;
        this.merchants = merchants;
        this.ledger = ledger;
    }

    public Settlement create(String m , String key){
        Idempotency.validation(key);
        Merchant merchant= merchants.lock(m);
        Settlement old= repo.findByMerchantIdAndIdempotencyKey(m, key).orElse(null);
        if(old!=null) return old;
        if(merchant.balance<=0) throw ApiException.conflict("No available balance to settle");
        Settlement s = new Settlement();
        s.id= Ids.next("stl");
        s.merchantId= m;
        s.idempotencyKey = key;
        s.amount = merchant.balance;
        repo.save(s);
        ledger.record(merchant,s.id,"SETTLEMENT",-s.amount);
        return s;
    }

    public List<Settlement> list(String s){
        return  repo.findByMerchantIdOrderByCreateAtDesc(s);
    }
}
