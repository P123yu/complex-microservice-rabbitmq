//package com.cms.b_service.consumer;
//
//
//import com.cms.b_service.dto.AEvent;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.stereotype.Component;
//
//@Component
//public class BConsumer {
//
//    @RabbitListener(queues = "inventory.order.queue")
////    public void consume(Object event){
//
//    public void consume(AEvent event) {
//
//        System.out.println("This is a b_service");
//        System.out.println(event);
//        System.out.println("Received event: " + String.valueOf(event));
//        System.out.println(event.getOrderId());
//
//    }
//}



package com.cms.b_service.consumer;

//import com.cms.b_service.dto.AEvent;
import org.springframework.amqp.rabbit.annotation.Queue; // Import this!
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class BConsumer {

    // ✨ CHANGED: Use queuesToDeclare instead of queues
    @RabbitListener(queuesToDeclare = @Queue(name = "inventory.order.queue", durable = "true"))
//    public void consume(AEvent event) {
//        System.out.println("This is a b_service");
//        System.out.println(event);
//        System.out.println("Received event: " + String.valueOf(event));
////        System.out.println(event.getOrderId());
//    }

    public void consume(Object event) {
        System.out.println("This is a b_service");
        System.out.println(event);
        System.out.println("Received event: " + String.valueOf(event));
//        System.out.println(event.getOrderId());
    }
}