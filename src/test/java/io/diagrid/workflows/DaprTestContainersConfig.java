package io.diagrid.workflows;

import io.dapr.testcontainers.Component;
import io.dapr.testcontainers.DaprContainer;
import io.dapr.testcontainers.DaprContainerConstants;
import io.dapr.testcontainers.Subscription;
import io.dapr.testcontainers.WorkflowDashboardContainer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.Network;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@TestConfiguration(proxyBeanMethods = false)
public class DaprTestContainersConfig {

  // daprd, placement and scheduler run on the same tag. CI sets DAPR_IMAGE_TAG (default 1.19.2).
  private static final String TAG = System.getenv().getOrDefault("DAPR_IMAGE_TAG", "1.19.2");

  Map<String, String> postgreSQLDetails = new HashMap<>();

  {{
    postgreSQLDetails.put("host", "postgresql");
    postgreSQLDetails.put("user", "postgres");
    postgreSQLDetails.put("password", "postgres");
    postgreSQLDetails.put("database", "dapr");
    postgreSQLDetails.put("port", "5432");
    postgreSQLDetails.put("actorStateStore", String.valueOf(true));

  }}

  private Component stateStoreComponent = new Component("kvstore",
      "state.postgresql", "v2", postgreSQLDetails);

  @Bean
  @ServiceConnection
  DaprContainer daprContainer(Network network, PostgreSQLContainer postgreSQLContainer,
                              RabbitMQContainer rabbitMQContainer) {

    Map<String, String> rabbitMqProperties = new HashMap<>();
    rabbitMqProperties.put("connectionString", "amqp://guest:guest@rabbitmq:5672");
    rabbitMqProperties.put("user", "guest");
    rabbitMqProperties.put("password", "guest");

    return new DaprContainer(DockerImageName.parse("daprio/daprd:" + TAG)
            .asCompatibleSubstituteFor(DaprContainerConstants.DAPR_RUNTIME_IMAGE_TAG))
        .withPlacementImage(DockerImageName.parse("daprio/placement:" + TAG)
            .asCompatibleSubstituteFor(DaprContainerConstants.DAPR_PLACEMENT_IMAGE_TAG))
        .withSchedulerImage(DockerImageName.parse("daprio/scheduler:" + TAG)
            .asCompatibleSubstituteFor(DaprContainerConstants.DAPR_SCHEDULER_IMAGE_TAG))
        .withNetwork(network)
        .withAppName("demo-dapr")
        .withAppPort(8080)
        .withComponent(stateStoreComponent)
        .withComponent(new Component("pubsub", "pubsub.rabbitmq", "v1", rabbitMqProperties))
        .withSubscription(new Subscription("demo-dapr", "pubsub", "topic", "/subscribe"))
        .withAppChannelAddress("host.testcontainers.internal")
        .withAppHealthCheckPath("/actuator/health")
        .dependsOn(postgreSQLContainer)
        .dependsOn(rabbitMQContainer);
  }

  @Bean
  public RabbitMQContainer rabbitMQContainer(Network network) {
    return new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.7.25-management-alpine"))
        .withExposedPorts(5672)
        .withNetworkAliases("rabbitmq")
        .withNetwork(network);
  }

  @Bean
  public WorkflowDashboardContainer workflowDashboard(Network network, PostgreSQLContainer postgreSQLContainer) {
    return new WorkflowDashboardContainer(WorkflowDashboardContainer.getDefaultImageName())
        .withNetwork(network)
        .withStateStoreComponent(stateStoreComponent)
        .withExposedPorts(8080)
        .dependsOn(postgreSQLContainer);
  }

  @Bean
  public PostgreSQLContainer postgreSQLContainer(Network network) {
    return new PostgreSQLContainer(DockerImageName.parse("postgres:17.5"))
        .withNetworkAliases("postgresql")
        .withDatabaseName("dapr")
        .withUsername("postgres")
        .withPassword("postgres")
        .withNetwork(network);
  }

  @Bean
  public Network getDaprNetwork(Environment env) {
    boolean reuse = env.getProperty("reuse", Boolean.class, false);
    if (reuse) {
      Network defaultDaprNetwork = new Network() {
        @Override
        public String getId() {
          return "dapr-network";
        }

        @Override
        public void close() {

        }

      };

      List<com.github.dockerjava.api.model.Network> networks = DockerClientFactory.instance().client().listNetworksCmd()
          .withNameFilter("dapr-network").exec();
      if (networks.isEmpty()) {
        Network.builder().createNetworkCmdModifier(cmd -> cmd.withName("dapr-network")).build().getId();
        return defaultDaprNetwork;
      } else {
        return defaultDaprNetwork;
      }
    } else {
      return Network.newNetwork();
    }
  }

}
