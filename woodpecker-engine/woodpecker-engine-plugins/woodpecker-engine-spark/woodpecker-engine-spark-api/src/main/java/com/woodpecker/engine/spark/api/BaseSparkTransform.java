package com.woodpecker.engine.spark.api;

import com.woodpecker.engine.api.component.Component;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public interface BaseSparkTransform extends Component {

    Dataset<Row> process(Dataset<Row> data, SparkRuntimeEnvironment env);
}
