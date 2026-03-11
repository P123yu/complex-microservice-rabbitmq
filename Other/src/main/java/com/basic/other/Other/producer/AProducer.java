package com.basic.other.Other.producer;

import com.cms.rabbitmq_common_service.constant.ExchangeNames;
import com.cms.rabbitmq_common_service.constant.RoutingKeys;
import com.cms.rabbitmq_common_service.sender.MessageSender;
import org.springframework.stereotype.Service;

@Service
public class AProducer {

    private final MessageSender messageSender;

    public AProducer(MessageSender messageSender) {
        this.messageSender = messageSender;
    }

    public void sendOrderCreatedEvent(Object event){

        System.out.println("this is called 12");

        messageSender.publish(
                ExchangeNames.A_EXCHANGE,
                RoutingKeys.A_KEY,
                event
        );

    }

}