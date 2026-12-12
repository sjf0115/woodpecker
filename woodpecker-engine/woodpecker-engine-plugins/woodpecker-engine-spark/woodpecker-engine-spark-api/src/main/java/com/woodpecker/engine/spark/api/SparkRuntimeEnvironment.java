package com.woodpecker.engine.spark.api;

import com.woodpecker.common.config.CheckResult;
import com.woodpecker.common.config.Config;
import com.woodpecker.engine.api.env.Execution;
import com.woodpecker.engine.api.env.RuntimeEnvironment;
import com.woodpecker.engine.spark.api.batch.SparkBatchExecution;
import com.woodpecker.engine.spark.api.dialect.HiveSqlDialect;
import org.apache.spark.SparkConf;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.jdbc.JdbcDialects;
import org.apache.spark.streaming.Seconds;
import org.apache.spark.streaming.StreamingContext;

import static com.woodpecker.common.ConfigConstants.ENABLE_SPARK_HIVE_SUPPORT;

public class SparkRuntimeEnvironment implements RuntimeEnvironment {

    private static final String TYPE = "type";
    private static final String STREAM = "stream";
    private static final String BATCH = "batch";

    private SparkSession sparkSession;

    private StreamingContext streamingContext;

    private Config config = new Config();

    public boolean enableSparkHiveSupport;

    @Override
    public void setConfig(Config config) {
        if(config != null) {
            this.config = config;
        }
    }

    @Override
    public Config getConfig() {
        return this.config;
    }

    @Override
    public CheckResult checkConfig() {
        return new CheckResult(true, "");
    }

    @Override
    public void prepare() {
        SparkSession.Builder configBuilder = SparkSession.builder().config(createSparkConf());
        Boolean enableHiveSupport = config.getBoolean(ENABLE_SPARK_HIVE_SUPPORT);
        enableSparkHiveSupport = Boolean.TRUE.equals(enableHiveSupport);
        if (enableSparkHiveSupport) {
            configBuilder.enableHiveSupport();
        }
        sparkSession = configBuilder.getOrCreate();
        JdbcDialects.registerDialect(new HiveSqlDialect());
        this.createStreamingContext();
    }

    private SparkConf createSparkConf() {
        SparkConf conf = new SparkConf();
        this.config.entrySet()
                .forEach(entry -> {
                    conf.set(entry.getKey(), String.valueOf(entry.getValue()));
        });
        conf.set("spark.sql.crossJoin.enabled","true");
        return conf;
    }

    private void createStreamingContext() {
        SparkConf conf = sparkSession.sparkContext().getConf();
        long duration = conf.getLong("spark.stream.batchDuration", 5);
        if (streamingContext == null) {
            streamingContext =
                    new StreamingContext(sparkSession.sparkContext(), Seconds.apply(duration));
        }
    }

    public SparkSession sparkSession() {
        return sparkSession;
    }

    public StreamingContext streamingContext() {
        return streamingContext;
    }

    public boolean enableSparkHiveSupport() {
        return enableSparkHiveSupport;
    }

    @Override
    public Execution getExecution() {
        Execution execution = null;
        if (BATCH.equals(config.getString(TYPE).toLowerCase())) {
            execution = new SparkBatchExecution(this);
        }
        return execution;
    }
}
