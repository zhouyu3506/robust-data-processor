package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.pubsub.v1.AckReplyConsumer;
import com.google.cloud.pubsub.v1.MessageReceiver;
import com.google.pubsub.v1.PubsubMessage;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component
public class PubSubMessageReceiver implements MessageReceiver {

    private static final Logger log = LoggerFactory.getLogger(PubSubMessageReceiver.class);

    private final WorkerService workerService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PubSubMessageReceiver(WorkerService workerService) {
        this.workerService = workerService;
    }

    @Override
    public void receiveMessage(PubsubMessage message, AckReplyConsumer consumer) {
        try {
            String data = message.getData().toStringUtf8();
            System.out.println("Raw pubsub message = " + data);

            PubSubEnvelope envelope = objectMapper.readValue(data, PubSubEnvelope.class);

            System.out.println("Parsed envelope:");
            System.out.println("name = " + envelope.name);
            System.out.println("msg = " + envelope.msg);

            NormalizedLog log = new NormalizedLog(
                    "tenant-1",
                    "log-001",
                    envelope.msg,
                    envelope.name
            );

            System.out.println("Parsed log = " + log);

            consumer.ack();

        } catch (Exception e) {
            e.printStackTrace();
            consumer.nack();
        }
    }


}


