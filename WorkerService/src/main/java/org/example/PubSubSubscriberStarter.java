package org.example;

import com.google.cloud.pubsub.v1.Subscriber;
import com.google.pubsub.v1.ProjectSubscriptionName;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PubSubSubscriberStarter {

    private Subscriber subscriber;

    public PubSubSubscriberStarter(
            @Value("${app.gcp.project-id}") String projectId,
            @Value("${app.gcp.subscription-id}") String subscriptionId,
            PubSubMessageReceiver messageReceiver
    ) {
        ProjectSubscriptionName subName =
                ProjectSubscriptionName.of(projectId, subscriptionId);

        this.subscriber = Subscriber.newBuilder(subName, messageReceiver).build();
        this.subscriber.startAsync().awaitRunning();

        System.out.println("WorkerService Subscriber started for " + subName.toString());
    }
}

