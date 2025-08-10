package org.mohaan.controllers;

import com.google.cloud.pubsub.v1.Publisher;
import com.google.protobuf.ByteString;
import com.google.pubsub.v1.PubsubMessage;
import com.google.pubsub.v1.TopicName;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

@RestController
public class PubSubController {

    private final String PROJECT_ID;
    private static final String TOPIC_ID = "my-topic";

    public PubSubController(@Value("${google.cloud.project-id}") String projectId) {
        PROJECT_ID = projectId;
    }

    @PostMapping("/publish")
    public String publishMessage(@RequestBody String payload)
            throws IOException, ExecutionException, InterruptedException {
        TopicName topicName = TopicName.of(PROJECT_ID, TOPIC_ID);
        Publisher publisher = Publisher.newBuilder(topicName).build();

        ByteString data = ByteString.copyFromUtf8(payload);
        PubsubMessage pubsubMessage = PubsubMessage.newBuilder()
                .setData(data)
                .build();

        String messageId = publisher.publish(pubsubMessage).get();
        publisher.shutdown();

        return "Published message with ID: " + messageId;
    }
}

