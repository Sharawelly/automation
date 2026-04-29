package configuration;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private final Properties prop;

    public ConfigReader() {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("config.properties");
            prop = new Properties();
            prop.load(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config.properties from classpath", e);
        }
    }

    public String get(String key) {
        return prop.getProperty(key);
    }
}
