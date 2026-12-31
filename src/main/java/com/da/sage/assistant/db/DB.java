/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:57:36                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-23 18:09:40                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.db;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.ibatis.mapping.MappedStatement;

import com.da.sage.assistant.service.sage.CommonDataService;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.core.net.ClientSSLOptions;
import io.vertx.jdbcclient.JDBCConnectOptions;
import io.vertx.jdbcclient.JDBCPool;
import io.vertx.mysqlclient.MySQLBuilder;
import io.vertx.mysqlclient.MySQLClient;
import io.vertx.mysqlclient.MySQLConnectOptions;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;
import lombok.extern.log4j.Log4j2;

/**
 * Important: if connection cannot be established, edit these files: -
 * /etc/crypto-policies/back-ends/java.config -
 * JAVA_HOME/lib/security/java.security
 */
@Log4j2
public class DB {
  public static final Map<String, Pool> pools = new HashMap<>();
  public static final Map<String, DB_TYPE> dbTypes = new HashMap<>();
  public static final Map<String, Integer> poolMaxSizes = new HashMap<>();
  private static final Map<String, AtomicInteger> activeQueryCounters = new ConcurrentHashMap<>();
  public static JsonObject config = null;
  public static Vertx vertx = null;

  public static void setupDB(Vertx vertx, JsonObject config) {
    // to skip if already initialized
    if (pools.size() > 0) {
      return;
    }

    DB.vertx = vertx;
    DB.config = config;
    JsonArray dataSource = config.getJsonArray("dataSource");

    for (int i = 0; i < dataSource.size(); i++) {
      JsonObject db = dataSource.getJsonObject(i);
      String typeStr = db.getString("type");
      String name = db.getString("name");
      DB_TYPE type = DB_TYPE.fromString(typeStr);
      if (type == null) {
        log.warn("Unsupported DB type: {}", typeStr);
        continue;
      }
      dbTypes.put(name, type);

      JsonObject dbConfig = db.getJsonObject("config");
      JsonObject poolConfig = db.getJsonObject("options");
      PoolOptions poolOptions = new PoolOptions(poolConfig);

      Pool pool = switch (type) {
        case MYSQL -> MySQLBuilder.pool()
            .with(poolOptions)
            .connectingTo(new MySQLConnectOptions(dbConfig).setSslOptions(new ClientSSLOptions().setTrustAll(true)))
            .using(vertx)
            .build();
        case MSSQL, SQLSERVER -> {
          // vertx jdbc pool with the mssql jdbc driver, connections are created,
          // validated and released by the vertx pool itself.
          JsonObject jdbcConfig = new JsonObject()
              .put("jdbcUrl", "jdbc:sqlserver://" + dbConfig.getString("host") + ":"
                  + dbConfig.getInteger("port", 1433) + ";databaseName=" + dbConfig.getString("database")
                  + ";encrypt=true;trustServerCertificate=true")
              .put("user", dbConfig.getString("user"))
              .put("password", dbConfig.getString("password"));
          JDBCConnectOptions connectOptions = new JDBCConnectOptions(jdbcConfig)
              .setQueryTimeout(dbConfig.getInteger("queryTimeout", 25));
          yield JDBCPool.pool(vertx, connectOptions, poolOptions);
        }
      };

      pools.put(name, pool);
      poolMaxSizes.put(name, poolOptions.getMaxSize());
      log.info("Data source {} ({}) ready, pool size: {}", name, typeStr, poolOptions.getMaxSize());
    }
  }

  public static int getPoolMaxSize(String name) {
    return poolMaxSizes.getOrDefault(name, 16);
  }

  /**
   * 当前已经建立（含空闲和占用）的连接数
   */
  public static int getPoolSize(String name) {
    Pool pool = pools.get(name);
    return pool == null ? 0 : pool.size();
  }

  private static AtomicInteger activeQueryCounter(String name) {
    return activeQueryCounters.computeIfAbsent(name, k -> new AtomicInteger(0));
  }

  /**
   * 当前正在执行的查询数（含预热和业务请求）
   */
  public static int getActiveQueryCount(String name) {
    return activeQueryCounter(name).get();
  }

  public static JsonArray getDataSource() {
    JsonArray jsonArray = new JsonArray();
    for (String key : pools.keySet()) {
      if ("sa".equals(key)) {
        continue;
      }
      jsonArray.add(JsonObject.of("name", key));
    }
    return jsonArray;
  }

  private static void logSqlError(String label, String sql, Object params, Throwable err) {
    log.error("SQL failed: {}\nSQL: {}\nparams: {}", label, sql, params, err);
  }

  /**
   * Run the statement on a connection borrowed from the pool, the connection is
   * always released (returned to the pool) when the statement completes.
   */
  private static Future<RowSet<Row>> executeQuery(String db, String sql, Tuple tuple) {
    Pool pool = pools.get(db);
    activeQueryCounter(db).incrementAndGet();
    Future<RowSet<Row>> future = (tuple == null || tuple.size() == 0)
        ? pool.query(sql).execute()
        : pool.preparedQuery(sql).execute(tuple);
    return future.onComplete(ar -> activeQueryCounter(db).decrementAndGet());
  }

  private static Future<RowSet<Row>> executeBatch(String db, String sql, List<Tuple> tuples) {
    activeQueryCounter(db).incrementAndGet();
    return pools.get(db).preparedQuery(sql).executeBatch(tuples)
        .onComplete(ar -> activeQueryCounter(db).decrementAndGet());
  }

  private static Future<JsonArray> selectBySqlRaw(String db, String sqlId, SqlWithTuple sqlWithTuple) {
    String sql = sqlWithTuple.getSql();
    Tuple tuple = sqlWithTuple.getTuple();
    long start = System.nanoTime();

    Future<RowSet<Row>> f1 = executeQuery(db, sql, tuple);

    return f1.map(rowSet -> {
      JsonArray list = new JsonArray();
      for (Row row : rowSet) {
        list.add(DBHelper.rowToJson(row));
      }

      log.trace("{} result: {}", sqlId, list);
      long end = System.nanoTime();
      long duration = end - start;
      if (duration > config.getLong("sqlSlowThreshold", 3_000_000_000L)) {
        log.warn("{} seconds: {}\n{}", sqlId, duration / 1_000_000_000.0, sql);
      } else {
        log.debug("{} seconds: {}\n{}", sqlId, duration / 1_000_000_000.0, sql);
      }

      return list;
    }).onFailure(e -> {
      logSqlError(sqlId, sql, tuple, e);
    });

  }

  public static Future<JsonArray> selectBySql(String db, String sqlTemplate, JsonObject params) {
    return selectBySqlRaw(db, "sqlTemplate", DBHelper.getQuerySql(sqlTemplate, params));
  }

  public static Future<JsonArray> selectBySqlId(String db, String sqlId, JsonObject params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);
    if (db.equals("sage")) { // add name for code
      String language = params.getString("Language", "ENG");

      return selectBySqlRaw(db, sqlId, DBHelper.getQuerySql(mappedStatement, params))
          .compose(data -> CommonDataService.addNameForCode(data, language));
    }
    return selectBySqlRaw(db, sqlId, DBHelper.getQuerySql(mappedStatement, params));
  }

  public static Future<JsonArray> selectBySqlIdWithCache(String db, String sqlId, JsonObject params) {
    // to ensure the order of params is consistent
    JsonObject newParams = new JsonObject(new TreeMap<>(params.getMap()));
    return DBQueryCache.get(db + "|" + sqlId + "|" + newParams.encode());
  }

  private static Future<Long> insertBySqlRaw(String db, String label, SqlWithTuple sqlWithTuple) {
    String sql = sqlWithTuple.getSql();
    Tuple tuple = sqlWithTuple.getTuple();

    return executeQuery(db, sql, tuple).compose(rowSet -> {
      switch (dbTypes.get(db)) {
        case MYSQL:
          Long insertId = rowSet.property(MySQLClient.LAST_INSERTED_ID);
          return insertId == null ? Future.failedFuture("Insert failed: no generated key")
              : Future.succeededFuture(insertId);
        case MSSQL:
        case SQLSERVER:
          List<Row> keys = rowSet.property(JDBCPool.GENERATED_KEYS_LIST).rows();
          if (keys.isEmpty()) {
            return Future.failedFuture("Insert failed: no generated key");
          }
          return Future.succeededFuture(keys.get(0).getLong(0));
        default:
          return Future.failedFuture("Insert failed: generated keys are not supported for " + dbTypes.get(db));
      }
    }).onFailure(e -> {
      logSqlError(label, sql, tuple, e);
    });
  }

  public static Future<Long> insertBySql(String db, String sqlTemplate, JsonObject params) {
    return insertBySqlRaw(db, "sqlTemplate", DBHelper.getInsertSql(sqlTemplate, params));
  }

  public static Future<Long> insertBySqlId(String db, String sqlId, JsonObject params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);

    return insertBySqlRaw(db, sqlId, DBHelper.getInsertSql(mappedStatement, params))
        .onSuccess(r -> DBQueryCache.invalidateByNameSpace(DBQueryCache.getNamespace(sqlId)));
  }

  private static Future<JsonArray> insertBySqlBatchRaw(String db, String label, SqlWithTuple sqlWithTuple) {
    String sql = sqlWithTuple.getSql();
    List<Tuple> tuples = sqlWithTuple.getTuples();

    return executeBatch(db, sql, tuples).compose(rowSet -> {
      JsonArray insertIds = new JsonArray();

      switch (dbTypes.get(db)) {
        case MYSQL:
          // native client only reports the last generated id, ids are consecutive
          // when auto_increment_increment is 1
          Long lastId = rowSet.property(MySQLClient.LAST_INSERTED_ID);
          if (lastId == null) {
            return Future.failedFuture("Insert failed: no generated key");
          }
          for (long id = lastId - tuples.size() + 1; id <= lastId; id++) {
            insertIds.add(id);
          }
        break;
        case MSSQL:
        case SQLSERVER:
          for (Row row : rowSet.property(JDBCPool.GENERATED_KEYS_LIST).rows()) {
            insertIds.add(row.getValue(0));
          }
        break;
        default:
          return Future.failedFuture("Insert failed: generated keys are not supported for " + dbTypes.get(db));
      }

      return Future.succeededFuture(insertIds);
    }).onFailure(e -> {
      logSqlError(label, sql, tuples.size() + " tuples", e);
    });

  }

  public static Future<JsonArray> insertBySqlBatch(String db, String sqlTemplate, JsonArray params) {
    return insertBySqlBatchRaw(db, "sqlTemplate", DBHelper.getInsertBatchSql(sqlTemplate, params));
  }

  public static Future<JsonArray> insertBySqlIdBatch(String db, String sqlId, JsonArray params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);

    return insertBySqlBatchRaw(db, sqlId, DBHelper.getInsertBatchSql(mappedStatement, params))
        .onSuccess(r -> DBQueryCache.invalidateByNameSpace(DBQueryCache.getNamespace(sqlId)));
  }

  private static Future<Long> executeUpdate(String db, String label, SqlWithTuple sqlWithTuple, String action) {
    String sql = sqlWithTuple.getSql();
    Tuple tuple = sqlWithTuple.getTuple();

    return executeQuery(db, sql, tuple).compose(rowSet -> {
      long affected = rowSet.rowCount();
      if (affected > 0) {
        return Future.succeededFuture(affected);
      } else {
        // return Future.failedFuture(action + " failed: no rows affected");
        return Future.succeededFuture(affected);
      }
    }).onFailure(e -> {
      logSqlError(label, sql, tuple, e);
    });
  }

  public static Future<Long> updateBySql(String db, String sqlTemplate, JsonObject params) {
    return executeUpdate(db, "sqlTemplate", DBHelper.getUpdateSql(sqlTemplate, params), "Update");
  }

  public static Future<Long> updateBySqlId(String db, String sqlId, JsonObject params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);

    return executeUpdate(db, sqlId, DBHelper.getUpdateSql(mappedStatement, params), "Update")
        .onSuccess(r -> DBQueryCache.invalidateByNameSpace(DBQueryCache.getNamespace(sqlId)));
  }

  public static Future<Long> deleteBySql(String db, String sqlTemplate, JsonObject params) {
    return executeUpdate(db, "sqlTemplate", DBHelper.getDeleteSql(sqlTemplate, params), "Delete");
  }

  public static Future<Long> deleteBySqlId(String db, String sqlId, JsonObject params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);

    return executeUpdate(db, sqlId, DBHelper.getDeleteSql(mappedStatement, params), "Delete")
        .onSuccess(r -> DBQueryCache.invalidateByNameSpace(DBQueryCache.getNamespace(sqlId)));
  }

  private static Future<Integer> deleteBySqlBatchRaw(String db, String label, SqlWithTuple sqlWithTuple) {
    String sql = sqlWithTuple.getSql();
    List<Tuple> tuples = sqlWithTuple.getTuples();

    return executeBatch(db, sql, tuples).compose(rowSet -> {
      Integer affected = rowSet.rowCount();
      if (affected > 0) {
        return Future.succeededFuture(affected);
      } else {
        // return Future.failedFuture("Delete failed: no rows affected");
        return Future.succeededFuture(affected);
      }
    }).onFailure(e -> {
      logSqlError(label, sql, tuples.size() + " tuples", e);
    });
  }

  public static Future<Integer> deleteBySqlBatch(String db, String sqlTemplate, JsonArray params) {
    return deleteBySqlBatchRaw(db, "sqlTemplate", DBHelper.getDeleteBatchSql(sqlTemplate, params));
  }

  public static Future<Integer> deleteBySqlIdBatch(String db, String sqlId, JsonArray params) {
    MappedStatement mappedStatement = MybatisHelper.getMappedStatementById(sqlId);

    return deleteBySqlBatchRaw(db, sqlId, DBHelper.getDeleteBatchSql(mappedStatement, params))
        .onSuccess(r -> DBQueryCache.invalidateByNameSpace(DBQueryCache.getNamespace(sqlId)));
  }

}