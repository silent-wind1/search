package com.yefeng;

import com.ververica.cdc.connectors.mysql.source.MySqlSource;
import com.ververica.cdc.connectors.mysql.table.StartupOptions;
import com.ververica.cdc.debezium.JsonDebeziumDeserializationSchema;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.streaming.api.datastream.DataStreamSource;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import java.util.Objects;

/**
 * @author wind
 * @description:
 * @date 2026/7/16 17:03
 */
public class FlinkMain {
    public static void main(String[] args) throws Exception {
        // 1. 创建环境
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.setParallelism(1);

        // 3. 构建 MySQL CDC Source
        MySqlSource<String> mySqlSource = MySqlSource.<String>builder()
                .serverTimeZone(env("MYSQL_SERVER_TIME_ZONE", "Asia/Shanghai"))
                .hostname(env("MYSQL_HOST", "localhost"))
                .port(Integer.parseInt(env("MYSQL_PORT", "3306")))
                .databaseList(env("MYSQL_DATABASE", "my_db"))
                .tableList(env("MYSQL_TABLE", "my_db.example"))
                .username(env("MYSQL_USERNAME", "root"))
                .password(requiredEnv("MYSQL_PASSWORD"))

                // initial(): 第一次启动时，读取全量数据，然后切换到 Binlog。
                // latest(): 只读取启动之后的新变更。
                .startupOptions(StartupOptions.initial())
                .deserializer(new JsonDebeziumDeserializationSchema()) // 将变更数据转为 JSON 字符串
                .build();

        // 4.读取数据
        DataStreamSource<String> source = env.fromSource(
                mySqlSource, WatermarkStrategy.noWatermarks(), "MySQL CDC Source"
        );

        // 打印
        source.print();


        // 执行
        env.execute();
    }

    private static String env(String name, String defaultValue) {
        return System.getenv().getOrDefault(name, defaultValue);
    }

    private static String requiredEnv(String name) {
        return Objects.requireNonNull(System.getenv(name), name + " environment variable is required");
    }
}
