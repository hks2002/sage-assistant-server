/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:31:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-23 12:53:01                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sage;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.da.sage.assistant.db.DB;
import com.github.benmanes.caffeine.cache.AsyncLoadingCache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class CommonDataService {
  private static final String namespace = "com.da.sage.assistant.mapper.sage";

// @formatter:off
public static final Map<String,String> SQL_MAP = Map.ofEntries(
    Map.entry("Country",             "BpLocationMapper.BP_COUNTRY"),
    Map.entry("UsState",             "BpLocationMapper.BP_US_STATE"),
    Map.entry("City",                "BpLocationMapper.BP_CITY"),
    Map.entry("Customer",            "BpCustomerMapper.BP_CUSTOMER_SHORT_NAME"),
    Map.entry("CustomerCategory",    "BpCustomerMapper.BP_CUSTOMER_CATEGORY"),
    Map.entry("CustomerType",        "BpCustomerMapper.BP_CUSTOMER_TYPE"),
    Map.entry("CustomerGeoRegion",   "BpCustomerMapper.BP_CUSTOMER_GEO_REGION"),
    Map.entry("Supplier",            "BpSupplierMapper.BP_SUPPLIER_SHORT_NAME"),
    Map.entry("SupplierCategory",    "BpSupplierMapper.BP_SUPPLIER_CATEGORY"),
    Map.entry("SupplierType",        "BpSupplierMapper.BP_SUPPLIER_TYPE"),
    Map.entry("SupplierSubType",     "BpSupplierMapper.BP_SUPPLIER_SUB_TYPE"),
    Map.entry("SupplierGeoRegion",   "BpSupplierMapper.BP_SUPPLIER_GEO_REGION"),
    Map.entry("Buyer",               "CommonMapper.BUYER_FIND_BY_LIKE"),
    Map.entry("QC",                  "CommonMapper.QC_FIND_BY_LIKE"),
    Map.entry("LogisticsOperator",   "CommonMapper.LOGISTICS_OPERATOR_FIND_BY_LIKE"),
    Map.entry("Representative",      "CommonMapper.REPRESENTATIVE_FIND_BY_LIKE"),
    Map.entry("Accountant",          "CommonMapper.ACCOUNTANT_FIND_BY_LIKE"),
    Map.entry("Developer",           "CommonMapper.DEVELOPER_FIND_BY_LIKE"),
    Map.entry("PnProgram",           "PnMapper.PN_PROGRAM"),
    Map.entry("PnFamily",            "PnMapper.PN_FAMILY"),
    Map.entry("PnGroup1",            "PnMapper.PN_GROUP1"),
    Map.entry("PnGroup2",            "PnMapper.PN_GROUP2"),
    Map.entry("PnGroup3",            "PnMapper.PN_GROUP3"),
    Map.entry("NCCat",               "QcMapper.NC_CATEGORY"),
    Map.entry("NCType",              "QcMapper.NC_TYPE")
);
// @formatter:on
  private static final String[] CODE_KEYS = SQL_MAP.keySet().toArray(new String[0]);
  private static final String keySeparator = "#";
  private static volatile boolean initializing = false;

  private static AsyncLoadingCache<String, String> cache = Caffeine.newBuilder()
      .maximumSize(300_000)
      .refreshAfterWrite(Duration.ofDays(1)) // let it could update
      .buildAsync((k, exec) -> {
        return getName(k).toCompletionStage()
            .toCompletableFuture();
      });

  public static Future<String> getName(String key) {
    if (key.indexOf(keySeparator) == -1) {
      log.warn("Invalid key format: {}", key);
      return Future.succeededFuture("");
    }
    String[] kv = key.split(keySeparator);
    String k = kv[0];
    String v = kv[1];
    String language = kv[2];

    return getName(SQL_MAP.get(k), k + "Name", JsonObject.of(k, v, "Language", language, "offset", 0, "limit", "1"));
  }

  public static Future<String> getName(String sqlId, String returnName, JsonObject params) {
    return DB.selectBySqlId("sage", namespace + "." + sqlId, params)
        .compose(data -> {
          if (data.size() == 0) {
            log.warn("Name not found: {}", params.encode());
            return Future.succeededFuture("");
          }
          return Future.succeededFuture(data.getJsonObject(0).getString(returnName, ""));
        });
  }

  public static Future<String> getCacheName(String key) {
    return Future.fromCompletionStage(cache.get(key));
  }

  private static final int LOAD_BATCH_SIZE = 5;

  public static Future<Void> initCommonData() {
    initializing = true;
    int totalBatches = (CODE_KEYS.length + LOAD_BATCH_SIZE - 1) / LOAD_BATCH_SIZE;
    log.info("Start preloading common data: {} types, {} batches (size {})", CODE_KEYS.length, totalBatches,
        LOAD_BATCH_SIZE);

    return loadBatch(0)
        .onComplete(r -> {
          initializing = false;
          log.info("Common data preload completed");
        })
        .mapEmpty();
  }

  private static Future<Void> loadBatch(int index) {
    if (index >= CODE_KEYS.length) {
      return Future.succeededFuture();
    }

    int end = Math.min(index + LOAD_BATCH_SIZE, CODE_KEYS.length);
    List<Future<Void>> batch = new ArrayList<>(end - index);
    for (int i = index; i < end; i++) {
      batch.add(loadCommonData(CODE_KEYS[i]));
    }

    return Future.all(batch).compose(v -> loadBatch(end));
  }

  private static Future<Void> loadCommonData(String k) {
    String sqlId = SQL_MAP.get(k);

    return DB.selectBySqlId("sage", namespace + "." + sqlId,
        JsonObject.of("Language", "ENG", "offset", 0, "limit", 10000))
        .compose(data -> {
          for (int i = 0; i < data.size(); i++) {
            JsonObject row = data.getJsonObject(i);
            String code = row.getString(k + "Code");
            String name = row.getString(k + "Name", "");
            if (code != null && !code.isEmpty() && !code.trim().isBlank()) {
              cache.put(k + keySeparator + code + keySeparator + "ENG", CompletableFuture.completedFuture(name));
            }
          }
          log.info("Preloaded {} {} entries", data.size(), k);
          return Future.<Void>succeededFuture();
        })
        .recover(err -> {
          log.warn("Failed to preload {}: {}", k, err.getMessage());
          return Future.<Void>succeededFuture();
        });
  }

  @SuppressWarnings("unchecked")
  public static Future<JsonArray> addNameForCode(JsonArray data, String language) {
    try {
      if (initializing || data.isEmpty()) {
        return Future.succeededFuture(data);
      }

      List<String> matchedKeys = new ArrayList<>();
      JsonObject first = data.getJsonObject(0);
      for (String k : CODE_KEYS) {
        if (first.containsKey(k + "Code")) {
          matchedKeys.add(k);
        }
      }
      if (matchedKeys.isEmpty()) {
        return Future.succeededFuture(data);
      }

      String[] keys = matchedKeys.toArray(new String[0]);
      List<Future<String>> names = new ArrayList<>();

      for (int i = 0; i < data.size(); i++) {
        JsonObject record = data.getJsonObject(i);
        for (String k : keys) {
          if (record.getString(k + "Code").trim().isBlank()) {
            names.add(Future.succeededFuture(""));
          } else {
            names.add(getCacheName(k + keySeparator + record.getString(k + "Code") + keySeparator + language));
          }
        }
      }

      return Future.all(names).map(r -> {
        int namesPerRecord = keys.length;
        for (int i = 0; i < data.size(); i++) {
          JsonObject record = data.getJsonObject(i);
          JsonObject reordered = new JsonObject();
          for (Map.Entry<String, Object> entry : record.getMap().entrySet()) {
            String field = entry.getKey();
            reordered.put(field, entry.getValue());
            for (int ki = 0; ki < keys.length; ki++) {
              if (field.equals(keys[ki] + "Code")) {
                reordered.put(keys[ki] + "Name", r.resultAt(i * namesPerRecord + ki));
                break;
              }
            }
          }

          data.getList().set(i, reordered);
        }
        return data;
      });

    } catch (Exception e) {
      log.error("{}", e);
      return Future.failedFuture(e.getMessage());
    }
  }
}