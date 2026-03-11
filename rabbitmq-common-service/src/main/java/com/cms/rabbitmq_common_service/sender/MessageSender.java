package com.cms.rabbitmq_common_service.sender;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
//@RequiredArgsConstructor
public class MessageSender {

    private  RabbitTemplate rabbitTemplate;

    public MessageSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /*
         Publish message to RabbitMQ
         */
    public void publish(String exchange, String routingKey, Object message) {

        rabbitTemplate.convertAndSend(exchange, routingKey, message);

        System.out.println("Message published to exchange: " + exchange +
                " with routingKey: " + routingKey);
    }

}