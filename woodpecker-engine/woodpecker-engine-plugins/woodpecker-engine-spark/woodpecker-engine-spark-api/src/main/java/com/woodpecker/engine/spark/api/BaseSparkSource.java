package com.woodpecker.engine.spark.api;

import com.woodpecker.engine.api.component.Component;

public interface BaseSparkSource<DATA> extends Component {

    DATA getData(SparkRuntimeEnvironment env);
}
