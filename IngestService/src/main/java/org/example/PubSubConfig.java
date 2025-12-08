package org.example;

import com.google.cloud.pubsub.v1.Publisher;
import com.google.pubsub.v1.TopicName;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PubSubConfig {

    @Bean
    public Publisher publisher() throws Exception {
        TopicName topic = TopicName.of("PROJECT_ID", "TOPIC_NAME");
        return Publisher.newBuilder(topic).build();
    }

}
