package com.woodpecker.connector.plugin;

public class HiveMetricScript extends JdbcMetricScript {

    @Override
    public String histogramActualValue(String uniqueKey, String where) {
        return "select concat(k, '\001', cast(count as string)) as actual_value_" + uniqueKey
                + " from (select if(${column} is null, 'NULL', cast(${column} as string)) as k, count(1) as count from ${table} "
                + where + " group by ${column} order by count desc limit 50) T";
    }
}
