package com.woodpecker.engine.spark.api.batch;

import com.woodpecker.engine.spark.api.BaseSparkSource;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public interface SparkBatchSource extends BaseSparkSource<Dataset<Row>> {
}
