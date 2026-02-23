package io.diagrid.workflows;

import io.dapr.spring.messaging.DaprMessagingTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PubSubRestController {

  private static final Logger logger = LoggerFactory.getLogger(PubSubRestController.class);

  @Autowired
  private DaprMessagingTemplate<Event> messagingTemplate;

  @PostMapping("/events")
  public String publishEvent(@RequestBody Event event) {
    logger.info("Publishing Event: " + event);
    messagingTemplate.send("topic", event);
    return "Event Published";
  }
}