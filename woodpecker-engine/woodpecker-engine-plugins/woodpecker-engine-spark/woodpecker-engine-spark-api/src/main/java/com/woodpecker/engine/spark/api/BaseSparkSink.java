package com.woodpecker.engine.spark.api;

import com.woodpecker.engine.api.component.Component;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public interface BaseSparkSink<OUT> extends Component {

    /**
     * output
     */
    OUT output(Dataset<Row> data, SparkRuntimeEnvironment environment);
}
