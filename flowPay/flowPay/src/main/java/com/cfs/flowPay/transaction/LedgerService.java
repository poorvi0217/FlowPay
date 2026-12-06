package com.cfs.flowPay.transaction;

import com.cfs.flowPay.common.Ids;
import com.cfs.flowPay.merchant.Merchant;
import org.springframework.stereotype.Service;

@Service
public class LedgerService {

    private final LedgerEntryRepository repo;

    public LedgerService(LedgerEntryRepository repo) {
        this.repo = repo;
    }

    public void record(Merchant m , String reference , String type, Long delta){
        m.balance= Math.addExact(m.balance,delta);
        LedgerEntry t= new LedgerEntry();
        t.id= Ids.next("txn");
        t.merchantId=m.id;
        t.referenceId=reference;
        t.type=type;
        t.amount=delta;
        t.balanceAfter=m.balance;
        repo.save(t);
    }
}
