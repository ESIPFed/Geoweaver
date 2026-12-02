package com.gw.utils;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;

/**
 * Settings read outside Spring beans (run log folder, run control folder, log flush interval,
 * keeping run files). Each one is looked up, in this order, as a JVM system property ({@code
 * -Dgeoweaver.run.log.dir=...}), an environment variable ({@code GEOWEAVER_RUN_LOG_DIR}), and
 * finally in the Spring configuration, which includes {@code ~/geoweaver/application.properties}.
 * Without the last step a setting written in {@code ~/geoweaver/application.properties} was
 * silently ignored, so long run logs went to the home folder instead of the configured disk.
 */
public final class GeoweaverSettings {

  private static volatile Environment environment;

  private GeoweaverSettings() {}

  /** Lets the settings see the Spring configuration as soon as it is loaded. */
  public static ApplicationListener<ApplicationEnvironmentPreparedEvent> listener() {
    return e -> use(e.getEnvironment());
  }

  /** The Spring configuration to read from; null removes it (tests). */
  public static void use(Environment env) {
    environment = env;
  }

  /** The value of a setting, trimmed, or null when it is not set anywhere. */
  public static String get(String property, String env) {
    String v = System.getProperty(property);
    if (blank(v) && env != null) v = System.getenv(env);
    Environment e = environment;
    if (blank(v) && e != null) v = e.getProperty(property);
    return blank(v) ? null : v.trim();
  }

  private static boolean blank(String v) {
    return v == null || v.isBlank();
  }
}
