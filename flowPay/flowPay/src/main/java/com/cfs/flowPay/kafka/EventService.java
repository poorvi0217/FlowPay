package com.cfs.flowPay.kafka;

import com.cfs.flowPay.common.Ids;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import static org.springframework.data.jpa.domain.AbstractPersistable_.id;
import java.util.Map;

@Service
public class EventService {
    private  final EventRepository repo;
    private final ObjectMapper json;

    public EventService(EventRepository repo, ObjectMapper json) {
        this.repo = repo;
        this.json = json;
    }

    public void create(String merchantId , String type , String referenceId , long amount){
        Event e = new Event();
        e.id = Ids.next("evt");
        e.merchantId= merchantId;
        e.type= type;
        try{
            e.payload= json.writeValueAsString(
                    Map.of(
                            "id",id,
                            "type",type,
                            "merchantId",merchantId,
                            "referenceId",referenceId,
                            "amount",amount,
                            "currency",
                            "INR",
                            "createdAt",
                            e.consumedAtl.toString()));
        }catch(Exception ex){
            throw new IllegalArgumentException(ex);
        }
        repo.save(e);
    }
}
