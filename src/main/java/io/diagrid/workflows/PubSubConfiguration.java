package io.diagrid.workflows;

import io.dapr.client.DaprClient;
import io.dapr.serializer.DaprObjectSerializer;
import io.dapr.spring.boot4.autoconfigure.client.Jackson3ObjectSerializer;
import io.dapr.spring.messaging.DaprMessagingTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class PubSubConfiguration {


  @Bean
  public DaprObjectSerializer daprObjectSerializer() {
    JsonMapper customMapper = JsonMapper.builder()
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
        .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .build();
    return new Jackson3ObjectSerializer(customMapper);
  }

  @Bean
  public DaprMessagingTemplate<Event> messagingTemplate(DaprClient daprClient) {
    return new DaprMessagingTemplate<>(daprClient, "pubsub", false);
  }
}