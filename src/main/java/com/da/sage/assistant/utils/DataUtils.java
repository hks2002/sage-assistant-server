/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:09:21                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-17 19:40:45                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.utils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataUtils {
  public static BigDecimal toBigDecimal(Object rawVal) {
    if (rawVal == null) {
      return BigDecimal.ZERO;
    }
    if (rawVal instanceof BigDecimal) {
      return (BigDecimal) rawVal;
    }
    if (rawVal instanceof Float) {
      return new BigDecimal(rawVal.toString());
    }
    if (rawVal instanceof Double) {
      return BigDecimal.valueOf((Double) rawVal);
    }
    if (rawVal instanceof Number) {
      return BigDecimal.valueOf(((Number) rawVal).longValue());
    }
    return new BigDecimal(rawVal.toString());
  }

  public static JsonArray groupSum(
      JsonArray data,
      List<String> groupByFields,
      List<String> sumFields,
      JsonObject additionalKeyValue) {

    int sumCount = sumFields.size();

    // sumsMap: key → BigDecimal[] accumulator (direct access, no JsonObject
    // round-trip)
    // rowMap: key → JsonObject (groupBy fields + additional only, for final output)
    Map<String, BigDecimal[]> sumsMap = new LinkedHashMap<>();
    Map<String, JsonObject> rowMap = new LinkedHashMap<>();

    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;

      // ========== build group key ==========
      StringBuilder keySb = new StringBuilder();
      for (String groupField : groupByFields) {
        String val = row.getString(groupField);
        keySb.append('|').append(val == null ? "" : val);
      }
      String groupKey = keySb.toString();

      // ========== get or create group ==========
      BigDecimal[] sums = sumsMap.get(groupKey);
      if (sums == null) {
        sums = new BigDecimal[sumCount];
        Arrays.fill(sums, BigDecimal.ZERO);
        sumsMap.put(groupKey, sums);

        JsonObject aggRow = new JsonObject();
        for (String gField : groupByFields) {
          aggRow.put(gField, row.getString(gField));
        }
        if (additionalKeyValue != null) {
          aggRow.mergeIn(additionalKeyValue);
        }
        rowMap.put(groupKey, aggRow);
      }

      // ========== accumulate directly into BigDecimal[] ==========
      for (int i = 0; i < sumCount; i++) {
        sums[i] = sums[i].add(toBigDecimal(row.getValue(sumFields.get(i))));
      }
    }

    // ========== write sum values back to rowMap and return ==========
    JsonArray result = new JsonArray();
    for (Map.Entry<String, BigDecimal[]> e : sumsMap.entrySet()) {
      JsonObject aggRow = rowMap.get(e.getKey());
      BigDecimal[] sums = e.getValue();
      for (int i = 0; i < sumCount; i++) {
        aggRow.put(sumFields.get(i), sums[i]);
      }
      result.add(aggRow);
    }
    return result;
  }

  public static BigDecimal sum(JsonArray data, String sumField, Predicate<JsonObject> filter) {
    BigDecimal sum = BigDecimal.ZERO;
    for (Object obj : data) {
      if (obj instanceof JsonObject) {
        JsonObject row = (JsonObject) obj;
        if (filter.test(row)) {
          sum = sum.add(toBigDecimal(row.getValue(sumField)));
        }
      }
    }
    return sum;
  }

  public static BigDecimal sum(List<JsonObject> data, String sumField, Predicate<JsonObject> filter) {
    BigDecimal sum = BigDecimal.ZERO;
    for (Object obj : data) {
      if (obj instanceof JsonObject) {
        JsonObject row = (JsonObject) obj;
        if (filter.test(row)) {
          sum = sum.add(toBigDecimal(row.getValue(sumField)));
        }
      }
    }
    return sum;
  }

  /**
   * SQL-style SELECT DISTINCT on the given keys.
   * For each row, take only the specified key fields and deduplicate by
   * their combined value (String-concatenated via buildKey, so values like
   * 1 (Integer) and 1.0 (BigDecimal) are considered the same — matching
   * SQL column semantics). First occurrence wins, input order preserved.
   *
   * @param data JsonArray of JsonObject
   * @param keys field names to DISTINCT by (also the only columns kept)
   * @return deduplicated JsonArray, each row containing only the key fields
   */
  public static JsonArray unique(JsonArray data, String... keys) {
    JsonArray result = new JsonArray();
    LinkedHashSet<String> seen = new LinkedHashSet<>();
    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      String key = buildKey(row, keys);
      if (seen.add(key)) {
        JsonObject slim = new JsonObject();
        for (String k : keys) {
          slim.put(k, row.getValue(k));
        }
        result.add(slim);
      }
    }
    return result;
  }

  public static Map<String, Integer> integerValues(JsonArray data, String target, String... keys) {
    Map<String, Integer> result = new java.util.HashMap<>();
    for (Object obj : data) {
      if (obj instanceof JsonObject) {
        JsonObject row = (JsonObject) obj;
        result.put(DataUtils.buildKey(row, keys), row.getInteger(target, 0));
      }
    }
    return result;
  }

  /**
   * Group rows by one or more key fields into Map<String, List<JsonObject>>
   *
   * @param data      JsonArray of JsonObject
   * @param keyFields fields to build the composite key, joined by ":"
   * @return grouped map; empty if data has no valid rows
   */
  public static Map<String, List<JsonObject>> groupBy(JsonArray data, String... keyFields) {
    Map<String, List<JsonObject>> result = new LinkedHashMap<>();
    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      String key = buildKey(row, keyFields);
      result.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
    }
    return result;
  }

  /**
   * Build a composite key from a JsonObject by joining key field values with ":"
   */
  public static String buildKey(JsonObject row, String... keyFields) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < keyFields.length; i++) {
      if (i > 0) {
        sb.append(':');
      }
      String val = row.getString(keyFields[i]);
      sb.append(val == null ? "" : val);
    }
    return sb.toString();
  }

  public static JsonArray topN(JsonArray data, String sortField, int topN, boolean asc) {
    List<JsonObject> rowList = new ArrayList<>();

    // ========== filter out invalid JsonObjects ==========
    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      rowList.add(row);
    }

    // ========== define custom comparator ==========
    Comparator<JsonObject> comparator = (o1, o2) -> {
      BigDecimal v1 = toBigDecimal(o1.getValue(sortField));
      BigDecimal v2 = toBigDecimal(o2.getValue(sortField));
      return v1.compareTo(v2);
    };

    if (!asc) {
      comparator = comparator.reversed();
    }

    // ========== sort JsonObjects ==========
    rowList.sort(comparator);

    // ========== extract topN ==========
    int endIndex = Math.min(topN, rowList.size());
    List<JsonObject> resultList = rowList.subList(0, endIndex);

    return new JsonArray(resultList);
  }

  public static String batchValue(JsonArray data) {
    if (data.isEmpty()) {
      return "";
    }
    List<String> fields = new ArrayList<>(data.getJsonObject(0).fieldNames());

    StringBuilder s = new StringBuilder("{\"");
    for (int i = 0; i < fields.size(); i++) {
      if (i > 0) {
        s.append("\", \"");
      }
      s.append(fields.get(i));
    }
    s.append("\"}");
    log.debug("batchValue fields: {}", s);

    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < data.size(); i++) {
      if (i > 0) {
        sb.append("\n");
      }

      JsonObject record = data.getJsonObject(i);
      boolean firstField = true;

      for (String field : record.fieldNames()) {
        if (!firstField) {
          sb.append("\t");
        }
        firstField = false;

        String value = record.getString(field);

        if (field.toUpperCase().endsWith("DATE")) {
          try {
            LocalDate date = LocalDate.parse(value);
            sb.append(date.format(DateTimeFormatter.ISO_LOCAL_DATE));
          } catch (Exception e) {
            sb.append(value);
          }
        } else {
          sb.append(value);
        }
      }
    }

    return sb.toString();
  }

}