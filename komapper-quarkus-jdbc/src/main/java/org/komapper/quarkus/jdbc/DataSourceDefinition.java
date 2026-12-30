package org.komapper.quarkus.jdbc;

public class DataSourceDefinition {
  public String name;
  public boolean isDefault;
  public String driver;
  public Integer batchSize;
  public Integer fetchSize;
  public Integer maxRows;
  public Integer queryTimeout;

  @Override
  public String toString() {
    return "DataSourceDefinition{"
        + "name='"
        + name
        + '\''
        + ", isDefault="
        + isDefault
        + ", dbKind="
        + driver
        + ", batchSize="
        + batchSize
        + ", fetchSize="
        + fetchSize
        + ", maxRows="
        + maxRows
        + ", queryTimeout="
        + queryTimeout
        + '}';
  }
}
