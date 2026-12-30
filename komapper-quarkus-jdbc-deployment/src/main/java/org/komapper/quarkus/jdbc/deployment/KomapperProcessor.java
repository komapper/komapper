package org.komapper.quarkus.jdbc.deployment;

import io.quarkus.agroal.DataSource;
import io.quarkus.agroal.spi.JdbcDataSourceBuildItem;
import io.quarkus.arc.deployment.AdditionalBeanBuildItem;
import io.quarkus.arc.deployment.SyntheticBeanBuildItem;
import io.quarkus.arc.deployment.UnremovableBeanBuildItem;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.annotations.ExecutionTime;
import io.quarkus.deployment.annotations.Record;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.nativeimage.ServiceProviderBuildItem;
import jakarta.enterprise.inject.Default;
import jakarta.inject.Singleton;
import jakarta.transaction.TransactionManager;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jboss.jandex.DotName;
import org.komapper.core.ClockProvider;
import org.komapper.core.ExecutionOptions;
import org.komapper.core.Logger;
import org.komapper.core.LoggerFacade;
import org.komapper.core.StatementInspector;
import org.komapper.core.StatisticManager;
import org.komapper.jdbc.JdbcDatabase;
import org.komapper.jdbc.JdbcDatabaseConfig;
import org.komapper.quarkus.jdbc.DataSourceDefinition;
import org.komapper.quarkus.jdbc.DataSourceResolver;
import org.komapper.quarkus.jdbc.DefaultDataSourceResolver;
import org.komapper.quarkus.jdbc.KomapperProducer;
import org.komapper.quarkus.jdbc.KomapperRecorder;

public class KomapperProcessor {
  public static final String FEATURE = "komapper";

  @BuildStep
  FeatureBuildItem feature() {
    return new FeatureBuildItem(FEATURE);
  }

  @BuildStep
  AdditionalBeanBuildItem additionalBeans() {
    return new AdditionalBeanBuildItem(KomapperProducer.class, DefaultDataSourceResolver.class);
  }

  @BuildStep
  UnremovableBeanBuildItem unremovable() {
    // KomapperRecorder looks up these beans programmatically.
    // Without this, Quarkus removes user-defined ones as unused, and the default beans are used.
    return UnremovableBeanBuildItem.beanTypes(
        TransactionManager.class,
        DataSourceResolver.class,
        ExecutionOptions.class,
        ClockProvider.class,
        Logger.class,
        LoggerFacade.class,
        StatementInspector.class,
        StatisticManager.class);
  }

  @BuildStep
  KomapperSettingsBuildItem komapperSettings(
      KomapperBuildTimeConfig buildTimeConfig, List<JdbcDataSourceBuildItem> dataSources) {
    var factory = new KomapperSettingsFactory(buildTimeConfig, dataSources);
    return new KomapperSettingsBuildItem(factory.create());
  }

  @BuildStep
  void registerNativeImageResources(BuildProducer<ServiceProviderBuildItem> serviceProvider) {
    var serviceInterfaces =
        List.of(
            "org.komapper.core.spi.DataTypeConverter",
            "org.komapper.core.spi.EntityMetamodelFactory",
            "org.komapper.core.spi.LoggerFactory",
            "org.komapper.core.spi.LoggerFacadeFactory",
            "org.komapper.core.spi.StatementInspectorFactory",
            "org.komapper.core.spi.StatisticManagerFactory",
            "org.komapper.core.spi.TemplateStatementBuilderFactory",
            "org.komapper.jdbc.spi.JdbcDataTypeProviderFactory",
            "org.komapper.jdbc.spi.JdbcDialectFactory",
            "org.komapper.jdbc.spi.JdbcUserDefinedDataType");
    for (var interfase : serviceInterfaces) {
      var item = ServiceProviderBuildItem.allProvidersFromClassPath(interfase);
      serviceProvider.produce(item);
    }
  }

  @BuildStep
  @Record(ExecutionTime.STATIC_INIT)
  void registerBeans(
      KomapperRecorder recorder,
      KomapperSettingsBuildItem komapperSettings,
      BuildProducer<SyntheticBeanBuildItem> syntheticBeans) {

    var settings = komapperSettings.getSettings();

    registerSyntheticBeans(
        settings.dataSourceDefinitions,
        syntheticBeans,
        JdbcDatabaseConfig.class,
        JdbcDatabaseConfig.class,
        recorder::configureJdbcDatabaseConfig);

    registerSyntheticBeans(
        settings.dataSourceDefinitions,
        syntheticBeans,
        JdbcDatabase.class,
        JdbcDatabase.class,
        recorder::configureJdbcDatabase);
  }

  private <BEAN> void registerSyntheticBeans(
      List<DataSourceDefinition> dataSourceDefinitions,
      BuildProducer<SyntheticBeanBuildItem> syntheticBeans,
      Class<? extends BEAN> implClazz,
      Class<BEAN> typeClazz,
      Function<DataSourceDefinition, Supplier<BEAN>> supplierCreator) {
    dataSourceDefinitions.stream()
        .map(
            dataSourceDefinition -> {
              SyntheticBeanBuildItem.ExtendedBeanConfigurator configurator =
                  SyntheticBeanBuildItem.configure(implClazz)
                      .addType(DotName.createSimple(typeClazz.getName()))
                      .scope(Singleton.class)
                      .unremovable()
                      .supplier(supplierCreator.apply(dataSourceDefinition));
              if (dataSourceDefinition.isDefault) {
                configurator.addQualifier().annotation(Default.class).done();
              } else {
                configurator
                    .addQualifier()
                    .annotation(DataSource.class)
                    .addValue("value", dataSourceDefinition.name)
                    .done();
              }
              return configurator.done();
            })
        .forEach(syntheticBeans::produce);
  }
}
