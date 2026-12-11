package com.cfs.flowPay.kafka;

import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
@ConditionalOnProperty(name = {"app.jobs-enabled","app.kafka-enabled"}, havingValue = "true")
public class OutBoxJObs {

    private static final Logger log = LoggerFactory.getLogger(OutBoxJObs.class);

}
