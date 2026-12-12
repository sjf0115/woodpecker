package com.woodpecker.engine.spark.executor;

import com.woodpecker.engine.executor.BaseWoodpeckerBootstrap;

import java.util.Base64;

public class SparkWoodpeckerBootstrap extends BaseWoodpeckerBootstrap {

    public static void main(String[] args) {
        SparkWoodpeckerBootstrap bootstrap = new SparkWoodpeckerBootstrap();
        if (args.length == 1) {
            String arg = args[0];
            args[0] = new String(Base64.getDecoder().decode(arg));
            bootstrap.execute(args);
        }
    }
}
