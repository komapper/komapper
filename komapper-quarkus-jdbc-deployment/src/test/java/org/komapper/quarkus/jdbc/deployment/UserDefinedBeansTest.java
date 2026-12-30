package org.komapper.quarkus.jdbc.deployment;

import static org.junit.jupiter.api.Assertions.assertSame;

import io.quarkus.test.QuarkusExtensionTest;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.komapper.core.ClockProvider;
import org.komapper.core.DefaultClockProvider;
import org.komapper.core.DefaultLoggerFacade;
import org.komapper.core.Logger;
import org.komapper.core.LoggerFacade;
import org.komapper.core.StatementInspector;
import org.komapper.core.StatisticManager;
import org.komapper.core.StatisticManagers;
import org.komapper.core.StdOutLogger;
import org.komapper.jdbc.JdbcDatabase;
import org.komapper.quarkus.jdbc.DataSourceResolver;

public class UserDefinedBeansTest {

  @RegisterExtension
  static final QuarkusExtensionTest APP =
      new QuarkusExtensionTest()
          .withApplicationRoot(jar -> jar.addClass(BeanProducer.class))
          .overrideConfigKey("quarkus.datasource.db-kind", "h2")
          .overrideConfigKey("quarkus.datasource.jdbc.url", "jdbc:h2:mem:test");

  @Inject JdbcDatabase database;

  @Test
  void clockProvider() {
    assertSame(BeanProducer.CLOCK_PROVIDER, database.getConfig().getClockProvider());
  }

  @Test
  void dataSourceResolver() {
    assertSame(BeanProducer.DATA_SOURCE, database.getConfig().getDataSource());
  }

  @Test
  void logger() {
    assertSame(BeanProducer.LOGGER, database.getConfig().getLogger());
  }

  @Test
  void loggerFacade() {
    assertSame(BeanProducer.LOGGER_FACADE, database.getConfig().getLoggerFacade());
  }

  @Test
  void statementInspector() {
    assertSame(BeanProducer.STATEMENT_INSPECTOR, database.getConfig().getStatementInspector());
  }

  @Test
  void statisticManager() {
    assertSame(BeanProducer.STATISTIC_MANAGER, database.getConfig().getStatisticManager());
  }

  @Singleton
  public static class BeanProducer {
    static final ClockProvider CLOCK_PROVIDER = new DefaultClockProvider();
    static final DataSource DATA_SOURCE = new JdbcDataSource();
    static final Logger LOGGER = new StdOutLogger();
    static final LoggerFacade LOGGER_FACADE = new DefaultLoggerFacade(LOGGER);
    static final StatementInspector STATEMENT_INSPECTOR = statement -> statement;
    static final StatisticManager STATISTIC_MANAGER = StatisticManagers.INSTANCE.get(true);

    @Produces
    @Singleton
    public ClockProvider clockProvider() {
      return CLOCK_PROVIDER;
    }

    @Produces
    @Singleton
    public DataSourceResolver dataSourceResolver() {
      return dataSourceName -> DATA_SOURCE;
    }

    @Produces
    @Singleton
    public Logger logger() {
      return LOGGER;
    }

    @Produces
    @Singleton
    public LoggerFacade loggerFacade() {
      return LOGGER_FACADE;
    }

    @Produces
    @Singleton
    public StatementInspector statementInspector() {
      return STATEMENT_INSPECTOR;
    }

    @Produces
    @Singleton
    public StatisticManager statisticManager() {
      return STATISTIC_MANAGER;
    }
  }
}
