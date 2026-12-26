package ch.owona.praxisportal;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/** Führt alle Feature-Dateien aus. Auswahl mit -Dtags, zum Beispiel -Dtags=@soap. */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "ch.owona.praxisportal.schritte")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "html:target/berichte/szenarien.html, junit:target/berichte/szenarien.xml")
class SzenarienTest {
}
