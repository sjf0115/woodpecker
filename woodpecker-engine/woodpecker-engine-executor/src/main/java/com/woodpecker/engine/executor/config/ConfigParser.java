package com.woodpecker.engine.executor.config;

import com.woodpecker.common.config.Config;
import com.woodpecker.common.config.ConfigRuntimeException;
import com.woodpecker.common.config.EnvConfig;
import com.woodpecker.common.config.WoodpeckerJobConfig;
import com.woodpecker.engine.api.component.Component;
import com.woodpecker.engine.api.env.RuntimeEnvironment;
import com.woodpecker.engine.executor.utils.JsonUtils;
import com.woodpecker.spi.PluginLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static com.woodpecker.engine.api.EngineConstants.PLUGIN_TYPE;
import static com.woodpecker.engine.api.EngineConstants.TYPE;

public class ConfigParser {

    private static final Logger logger = LoggerFactory.getLogger(ConfigParser.class);

    private final String configFile;

    private final WoodpeckerJobConfig config;

    private final EnvConfig envConfig;

    private final RuntimeEnvironment env;

    public ConfigParser(String configFile){
        this.configFile = configFile;
        this.config = load();
        this.envConfig = config.getEnvConfig();
        this.env = createRuntimeEnvironment();
    }

    private WoodpeckerJobConfig load() {

        if (configFile.isEmpty()) {
            throw new ConfigRuntimeException("Please specify config file");
        }

        logger.info("Loading config file: " + configFile);

        WoodpeckerJobConfig config = JsonUtils.parseObject(configFile, WoodpeckerJobConfig.class);

        logger.info("config after parse: " + JsonUtils.toJsonString(config));

        return config;
    }

    private RuntimeEnvironment createRuntimeEnvironment() {
        RuntimeEnvironment env = PluginLoader
                .getPluginLoader(RuntimeEnvironment.class)
                .getNewPlugin(envConfig.getEngine());
        Config config = new Config(envConfig.getConfig());
        config.put(TYPE, envConfig.getType());
        env.setConfig(config);
        env.prepare();
        return env;
    }

    public RuntimeEnvironment getRuntimeEnvironment() {
        return env;
    }

    public List<Component> getSourcePlugins() {
        List<Component> sourcePluginList = new ArrayList<>();
        config.getSourceParameters().forEach(sourceConfig -> {
            String pluginName = String.format("%s-%s-%s-source", envConfig.getEngine(), envConfig.getType(), sourceConfig.getPlugin());
            Component component = PluginLoader
                    .getPluginLoader(Component.class)
                    .getNewPlugin(pluginName);
            sourceConfig.getConfig().put(PLUGIN_TYPE, sourceConfig.getType());
            component.setConfig(new Config(sourceConfig.getConfig()));
            sourcePluginList.add(component);
        });
        return sourcePluginList;
    }

    public List<Component> getSinkPlugins() {
        List<Component> sinkPluginList = new ArrayList<>();
        config.getSinkParameters().forEach(sinkConfig -> {
            String pluginName = String.format("%s-%s-%s-sink", envConfig.getEngine(), envConfig.getType(), sinkConfig.getPlugin());
            Component component = PluginLoader
                    .getPluginLoader(Component.class)
                    .getNewPlugin(pluginName);
            sinkConfig.getConfig().put(PLUGIN_TYPE, sinkConfig.getType());
            component.setConfig(new Config(sinkConfig.getConfig()));
            sinkPluginList.add(component);
        });
        return sinkPluginList;
    }

    public List<Component> getTransformPlugins() {
        List<Component> transformPluginList = new ArrayList<>();
        config.getTransformParameters().forEach(transformConfig -> {
            String pluginName = String.format("%s-%s-%s-transform", envConfig.getEngine(), envConfig.getType(), transformConfig.getPlugin());
            Component component = PluginLoader
                    .getPluginLoader(Component.class)
                    .getNewPlugin(pluginName);
            transformConfig.getConfig().put(PLUGIN_TYPE, transformConfig.getType());
            component.setConfig(new Config(transformConfig.getConfig()));
            transformPluginList.add(component);
        });
        return transformPluginList;
    }
}
