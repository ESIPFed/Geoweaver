package com.gw.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class GeoweaverSettingsTest {

  @AfterEach
  void reset() {
    GeoweaverSettings.use(null);
    System.clearProperty("geoweaver.run.log.dir");
    System.clearProperty("geoweaver.log.flush.ms");
  }

  @Test
  void runLogFolderFromApplicationPropertiesIsUsed() {
    // a value only in ~/geoweaver/application.properties (part of the Spring configuration)
    GeoweaverSettings.use(new MockEnvironment().withProperty("geoweaver.run.log.dir", "/data/gw-run-logs"));
    assertThat(RunLogStore.directory()).isEqualTo(new File("/data/gw-run-logs"));
  }

  @Test
  void systemPropertyWinsOverApplicationProperties() {
    GeoweaverSettings.use(new MockEnvironment().withProperty("geoweaver.run.log.dir", "/from/properties"));
    System.setProperty("geoweaver.run.log.dir", "/from/flag");
    assertThat(RunLogStore.directory()).isEqualTo(new File("/from/flag"));
  }

  @Test
  void otherSettingsReadApplicationPropertiesToo() {
    GeoweaverSettings.use(new MockEnvironment()
        .withProperty("geoweaver.log.flush.ms", " 1234 ")
        .withProperty("geoweaver.run.control.dir", "/data/gw-control"));
    assertThat(LogFlushThrottle.configuredIntervalMs()).isEqualTo(1234L);
    assertThat(RunStopRequests.directory()).isEqualTo(new File("/data/gw-control"));
  }

  @Test
  void unsetOrBlankIsNull() {
    GeoweaverSettings.use(new MockEnvironment().withProperty("geoweaver.some.setting", "  "));
    assertThat(GeoweaverSettings.get("geoweaver.some.setting", null)).isNull();
    assertThat(GeoweaverSettings.get("geoweaver.not.there", "GEOWEAVER_NOT_THERE_XYZ")).isNull();
  }
}
