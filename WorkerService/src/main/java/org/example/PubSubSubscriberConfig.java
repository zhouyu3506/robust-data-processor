package org.example;

import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PubSubSubscriberConfig {

    private final PubSubMessageReceiver receiver;
    private Subscriber subscriber;

    @Value("${app.gcp.project-id}")
    private String projectId;

    @Value("${app.gcp.subscription-id}")
    private String subscriptionId;

    public PubSubSubscriberConfig(PubSubMessageReceiver receiver) {
        this.receiver = receiver;
    }

    @PostConstruct
    public void startSubscriber() {
        ProjectSubscriptionName subscriptionName =
                ProjectSubscriptionName.of(projectId, subscriptionId);

        this.subscriber = Subscriber.newBuilder(subscriptionName, receiver).build();
        this.subscriber.startAsync().awaitRunning();

        System.out.println("WorkerService subscriber started: " + subscriptionName);
    }

    @PreDestroy
    public void stopSubscriber() {
        if (this.subscriber != null) {
            System.out.println("Stopping WorkerService subscriber...");
            this.subscriber.stopAsync();
        }
    }
}

