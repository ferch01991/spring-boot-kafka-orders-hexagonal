package com.faherrera.orders;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

@Suite
@IncludeEngines("cucumber")
// 1. Le decimos dónde están los archivos de texto (.feature)
@SelectClasspathResource("features")
// 2. Le decimos en qué paquete de Java están las clases con @Dado, @Cuando, @Entonces
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.faherrera.orders.steps")
public class CucumberTestRunner {
}
