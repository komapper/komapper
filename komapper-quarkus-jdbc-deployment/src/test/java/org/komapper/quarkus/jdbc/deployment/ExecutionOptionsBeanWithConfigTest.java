package org.komapper.quarkus.jdbc.deployment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.komapper.core.ExecutionOptions;
import org.komapper.jdbc.JdbcDatabase;

public class ExecutionOptionsBeanWithConfigTest {

  @RegisterExtension
  static final QuarkusExtensionTest APP =
      new QuarkusExtensionTest()
          .withApplicationRoot(jar -> jar.addClass(ExecutionOptionsProducer.class))
          .overrideConfigKey("quarkus.datasource.db-kind", "h2")
          .overrideConfigKey("quarkus.datasource.jdbc.url", "jdbc:h2:mem:test")
          .overrideConfigKey("quarkus.komapper.batch-size", "10")
          .overrideConfigKey("quarkus.komapper.query-timeout", "0");

  @Inject JdbcDatabase database;

  @Test
  void test() {
    assertEquals(
        new ExecutionOptions(10, 2, 3, 0, true), database.getConfig().getExecutionOptions());
  }

  @Singleton
  public static class ExecutionOptionsProducer {
    @Produces
    @Singleton
    public ExecutionOptions executionOptions() {
      return new ExecutionOptions(1, 2, 3, 4, true);
    }
  }
}
