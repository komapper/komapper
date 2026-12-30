package org.komapper.quarkus.jdbc.deployment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.quarkus.test.QuarkusExtensionTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.komapper.core.ExecutionOptions;
import org.komapper.jdbc.JdbcDatabase;

public class ExecutionOptionsConfigTest {

  @RegisterExtension
  static final QuarkusExtensionTest APP =
      new QuarkusExtensionTest()
          .withApplicationRoot(jar -> {})
          .overrideConfigKey("quarkus.datasource.db-kind", "h2")
          .overrideConfigKey("quarkus.datasource.jdbc.url", "jdbc:h2:mem:test")
          .overrideConfigKey("quarkus.komapper.batch-size", "10")
          .overrideConfigKey("quarkus.komapper.fetch-size", "20")
          .overrideConfigKey("quarkus.komapper.max-rows", "30")
          .overrideConfigKey("quarkus.komapper.query-timeout", "40");

  @Inject JdbcDatabase database;

  @Test
  void test() {
    assertEquals(
        new ExecutionOptions(10, 20, 30, 40, null), database.getConfig().getExecutionOptions());
  }
}
