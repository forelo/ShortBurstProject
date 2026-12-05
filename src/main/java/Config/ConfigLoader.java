package Config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        try {
            InputStream configFile = ConfigLoader.class
                    .getClassLoader()
                    .getResourceAsStream("config.properties");

            properties.load(configFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ConfigLoader() {
    }

    public static String getProperty(String name) {
        return properties.getProperty(name);
    }
}
