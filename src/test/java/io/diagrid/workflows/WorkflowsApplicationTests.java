package io.diagrid.workflows;

import io.dapr.spring.boot4.autoconfigure.client.DaprClientSB4AutoConfiguration;
import io.dapr.springboot.DaprAutoConfiguration;
import io.dapr.testcontainers.DaprContainer;
import io.dapr.testcontainers.wait.strategy.DaprWait;
import io.dapr.workflows.client.DaprWorkflowClient;
import io.dapr.workflows.client.WorkflowRuntimeStatus;
import io.diagrid.workflows.services.CounterService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest(classes = {TestWorkflowsApplication.class, DaprTestContainersConfig.class,
                    DaprAutoConfiguration.class},
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class WorkflowsApplicationTests {


  @LocalServerPort
  private int port;

  @Autowired
  private CounterService counterService;

  @Autowired
  private TestSubscriberRestController subscriberController;

  @Autowired
  private DaprContainer daprContainer;

  @Autowired
  private DaprWorkflowClient workflowClient;


  RestTestClient client;

  @BeforeEach
  void setUp() {
    client = RestTestClient.bindToServer()
        .baseUrl("http://localhost:" + port)
        .build();
    org.testcontainers.Testcontainers.exposeHostPorts(8080);
    DaprWait.forSubscription("pubsub", "topic").waitUntilReady(daprContainer);
  }

  @AfterEach
  void cleanUp() {
    subscriberController.getAllEvents().clear();
  }


  @Test
	void testSimpleWorkflow () {

    int counterBeforeWorkflow = counterService.getCounter();
    EntityExchangeResult<String> instanceId = client.post()
        .uri("/start").exchange()
        .expectStatus().isOk().returnResult(String.class);

    assertNotNull(instanceId.getResponseBody());

    // Check that the workflow completed successfully
    await().atMost(Duration.ofSeconds(30))
        .pollDelay(500, TimeUnit.MILLISECONDS)
        .pollInterval(500, TimeUnit.MILLISECONDS)
        .until(() -> {
          return counterService.getCounter() > counterBeforeWorkflow;
        });

	}

  @Test
  void testPubSubMessaging() {
    Event event = new Event("1", "Hello PubSub", null);

    client.post()
        .uri("/events")
        .contentType(MediaType.APPLICATION_JSON)
        .body(event)
        .exchange()
        .expectStatus().isOk();

    await().atMost(Duration.ofSeconds(15))
        .until(subscriberController.getAllEvents()::size, equalTo(1));
  }

  @Test
  void testPubSubMessagingWithJackson3Serialization() {
    Event event = new Event("42", "Serialization Test", "userSignUp");

    client.post()
        .uri("/events")
        .contentType(MediaType.APPLICATION_JSON)
        .body(event)
        .exchange()
        .expectStatus().isOk();

    await().atMost(Duration.ofSeconds(15))
        .until(subscriberController.getAllEvents()::size, equalTo(1));

    Map<String, Object> cloudEvent = subscriberController.getAllEvents().get(0);
    assertNotNull(cloudEvent.get("data"));

    // The data field contains the serialized Event - verify snake_case naming was applied
    @SuppressWarnings("unchecked")
    Map<String, Object> data = (Map<String, Object>) cloudEvent.get("data");

    // Jackson3ObjectSerializer with SNAKE_CASE strategy converts "eventType" -> "event_type"
    assertTrue(data.containsKey("event_type"), "Expected snake_case key 'event_type' but got keys: " + data.keySet());
    assertFalse(data.containsKey("eventType"), "Should not contain camelCase key 'eventType'");
    assertEquals("userSignUp", data.get("event_type"));
    assertEquals("42", data.get("id"));
    assertEquals("Serialization Test", data.get("message"));
  }

  @Test
  void startReturnsInstanceIdAndWorkflowCompletesWithOutput() throws Exception {
    EntityExchangeResult<String> result = client.post()
        .uri("/start").exchange()
        .expectStatus().isOk().returnResult(String.class);

    String instanceId = result.getResponseBody();
    assertNotNull(instanceId);
    assertFalse(instanceId.isBlank());

    var state = workflowClient.waitForWorkflowCompletion(instanceId, Duration.ofSeconds(30), true);
    assertNotNull(state);
    assertEquals(WorkflowRuntimeStatus.COMPLETED, state.getRuntimeStatus());
    assertEquals("Workflow completed", state.readOutputAs(String.class));
  }

  @Test
  void eventsEndpointReturnsConfirmationText() {
    Event event = new Event("7", "Payload check", null);

    EntityExchangeResult<String> result = client.post()
        .uri("/events")
        .contentType(MediaType.APPLICATION_JSON)
        .body(event)
        .exchange()
        .expectStatus().isOk().returnResult(String.class);

    assertEquals("Event Published", result.getResponseBody());

    await().atMost(Duration.ofSeconds(15))
        .until(subscriberController.getAllEvents()::size, equalTo(1));
  }

}
