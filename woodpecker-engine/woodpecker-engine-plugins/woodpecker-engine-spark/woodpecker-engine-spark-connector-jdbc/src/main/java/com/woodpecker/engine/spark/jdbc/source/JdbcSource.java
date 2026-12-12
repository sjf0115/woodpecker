package com.woodpecker.engine.spark.jdbc.source;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.config.Config;
import com.woodpecker.common.utils.StringUtils;
import com.woodpecker.common.utils.TypesafeConfigUtils;
import com.woodpecker.engine.api.env.RuntimeEnvironment;
import com.woodpecker.engine.executor.utils.ParserUtils;
import com.woodpecker.engine.spark.api.SparkRuntimeEnvironment;
import com.woodpecker.engine.spark.api.batch.SparkBatchSource;
import org.apache.spark.sql.DataFrameReader;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import static com.woodpecker.common.ConfigConstants.*;

public class JdbcSource implements SparkBatchSource {

    private Config config = new Config();

    @Override
    public void setConfig(Config config) {
        if(config != null) {
            this.config = config;
        }
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public CheckResult checkConfig() {
        List<String> requiredOptions = Arrays.asList(URL, TABLE, USER);

        List<String> nonExistsOptions = new ArrayList<>();
        requiredOptions.forEach(x->{
            if(!config.has(x)){
                nonExistsOptions.add(x);
            }
        });

        if (!nonExistsOptions.isEmpty()) {
            return new CheckResult(
                    false,
                    "please specify " + nonExistsOptions.stream().map(option ->
                            "[" + option + "]").collect(Collectors.joining(",")) + " as non-empty string");
        } else {
            return new CheckResult(true, "");
        }
    }

    @Override
    public void prepare(RuntimeEnvironment prepareEnv) {

    }

    @Override
    public Dataset<Row> getData(SparkRuntimeEnvironment env) {
        String driver = config.getString(DRIVER);
        if (env.enableSparkHiveSupport() && "org.apache.hive.jdbc.HiveDriver".equals(driver)) {
           return hiveSourceData(env);
        }

        Properties properties = new Properties();
        properties.setProperty(USER, config.getString(USER));
        properties.setProperty(DRIVER, config.getString(DRIVER));
        String password = config.getString(PASSWORD);
        if (!StringUtils.isEmptyOrNullStr(password)) {
            properties.put(PASSWORD, ParserUtils.decode(password));
        }

        Config jdbcConfig = TypesafeConfigUtils.extractSubConfigThrowable(config, "jdbc.", false);

        if (!jdbcConfig.isEmpty()) {
            jdbcConfig.entrySet().forEach(x -> {
                properties.put(x.getKey(),String.valueOf(x.getValue()));
            });
        }

        DataFrameReader reader = new DataFrameReader(env.sparkSession());
        return reader.jdbc(config.getString(URL), config.getString(TABLE), properties);
    }

    private Dataset<Row> hiveSourceData(SparkRuntimeEnvironment env) {
        String dataBase = config.getString(DATABASE);
        SparkSession sparkSession = env.sparkSession();
        if (StringUtils.isNotEmpty(dataBase)) {
            sparkSession.sql("USE " + dataBase);
        }

        return sparkSession.table(config.getString(TABLE));
    }

}
