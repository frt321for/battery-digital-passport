package com.battery.passport.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * 从项目根目录的 .env 文件加载环境变量到 Spring 上下文
 * 优先级：系统环境变量 > .env 文件
 */
public class DotenvConfig implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        ConfigurableEnvironment env = applicationContext.getEnvironment();
        Properties props = new Properties();

        // 查找 .env 文件（从工作目录向上查找）
        Path envFile = findEnvFile();
        if (envFile == null) return;

        try (BufferedReader reader = Files.newBufferedReader(envFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                int eqIndex = line.indexOf('=');
                if (eqIndex <= 0) continue;

                String key = line.substring(0, eqIndex).trim();
                String value = line.substring(eqIndex + 1).trim();

                // 去掉引号
                if (value.length() >= 2 &&
                    ((value.startsWith("\"") && value.endsWith("\"")) ||
                     (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }

                // 只在系统环境变量不存在时才设置
                if (System.getProperty(key) == null && System.getenv(key) == null) {
                    props.setProperty(key, value);
                }
            }
        } catch (IOException e) {
            // .env 文件不存在或读取失败，静默忽略
        }

        if (!props.isEmpty()) {
            env.getPropertySources().addLast(new PropertiesPropertySource("dotenv", props));
        }
    }

    private Path findEnvFile() {
        // 优先查找当前工作目录
        Path current = Paths.get(System.getProperty("user.dir"));
        for (Path dir = current; dir != null; dir = dir.getParent()) {
            Path envFile = dir.resolve(".env");
            if (Files.exists(envFile) && Files.isRegularFile(envFile)) {
                return envFile;
            }
        }
        return null;
    }
}
