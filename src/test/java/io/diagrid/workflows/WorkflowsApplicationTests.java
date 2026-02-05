package io.diagrid.workflows;

import io.diagrid.workflows.services.CounterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest(classes = {TestWorkflowsApplication.class, DaprTestContainersConfig.class},
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class WorkflowsApplicationTests {


  @LocalServerPort
  private int port;

  @Autowired
  private CounterService counterService;

  RestTestClient client;

  @BeforeEach
  void setUp() {
    client = RestTestClient.bindToServer()
        .baseUrl("http://localhost:" + port)
        .build();
    org.testcontainers.Testcontainers.exposeHostPorts(8080);

  }


  @Test
	void testSimpleWorkflow () {

    int counterBeforeWorkflow = counterService.getCounter();
    EntityExchangeResult<String> instanceId = client.post()
        .uri("/start").exchange()
        .expectStatus().isOk().returnResult(String.class);

    assertNotNull(instanceId.getResponseBody());

    // Check that the workflow completed successfully
    await().atMost(Duration.ofSeconds(2))
        .pollDelay(500, TimeUnit.MILLISECONDS)
        .pollInterval(500, TimeUnit.MILLISECONDS)
        .until(() -> {
          return counterService.getCounter() > counterBeforeWorkflow;
        });

	}

}
