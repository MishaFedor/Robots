package config;

import java.io.*;
import java.util.Properties;

public class ConfigKeeper
{
    private final Properties properties;
    private final String configFilePath;

    private ConfigKeeper(String configFilePath, Properties properties)
    {
        this.configFilePath = configFilePath;
        this.properties = properties != null ? properties : new Properties();
    }

    public static ConfigKeeper load(String configFilePath)
    {
        Properties props = new Properties();

        File configFile = new File(configFilePath);
        if (configFile.exists()) {
            try (FileInputStream input = new FileInputStream(configFile))
            {
                props.load(input);
            } catch (IOException e)
            {
                System.err.println("Не удалось загрузить конфигурацию: " + e.getMessage());
            }
        }

        return new ConfigKeeper(configFilePath, props);
    }

    public void save() {
        File configFile = new File(configFilePath);
        File parentDir = configFile.getParentFile();
        if (parentDir != null && !parentDir.exists())
        {
            parentDir.mkdirs();
        }

        try (FileOutputStream output = new FileOutputStream(configFile))
        {
            properties.store(output, "Application Configuration");
        } catch (IOException e)
        {
            System.err.println("Не удалось сохранить конфигурацию: " + e.getMessage());
        }
    }

    public void putInt(String key, int value)
    {
        properties.setProperty(key, String.valueOf(value));
    }

    public int getInt(String key, int defaultValue)
    {
        String value = properties.getProperty(key);
        if (value != null)
        {
            try
            {
                return Integer.parseInt(value);
            }
            catch (NumberFormatException e)
            {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public void putBoolean(String key, boolean value)
    {
        properties.setProperty(key, String.valueOf(value));
    }

    public boolean getBoolean(String key, boolean defaultValue)
    {
        String value = properties.getProperty(key);
        if (value != null)
        {
            return Boolean.parseBoolean(value);
        }
        return defaultValue;
    }

    public boolean containsKey(String key)
    {
        return properties.containsKey(key);
    }
}
