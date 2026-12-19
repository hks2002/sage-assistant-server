/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:20:54                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 12:56:59                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sage;

import java.util.List;
import java.util.TreeMap;

import com.da.sage.assistant.db.DB;
import com.da.sage.assistant.serviceStatic.FS;
import com.da.sage.assistant.utils.DataUtils;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQuerySumService {
  private static final String NS = "com.da.sage.assistant.mapper.sage";

  /**
   * Query Sage data via mapper, optionally convert currencies then group-sum.
   * <p>
   * Special params handled (stripped before SQL execution):
   * <ul>
   * <li>{@code CurrencyTo} + {@code CurrencyDate} — convert every monetary
   * field</li>
   * <li>{@code SumGroupByFields} — comma-separated fields to group by</li>
   * <li>{@code SumTargetFields} — comma-separated numeric fields to sum per
   * group</li>
   * </ul>
   *
   * @param params Query parameters plus optional currency / grouping controls
   * @param sqlId  Mapper sqlId under namespace
   *               {@code com.da.sage.assistant.mapper.sage}
   * @return A future completed with the sum-aggregated result rows
   */
  public Future<JsonArray> querySum(JsonObject params, String sqlId) {
    // ignore the CurrencyTo,CurrencyDate,SumGroupByFields,SumTargetFields
    JsonObject newParams = params.copy();
    newParams.remove("CurrencyTo");
    newParams.remove("CurrencyDate");
    newParams.remove("SumGroupByFields");
    newParams.remove("SumTargetFields");
    JsonObject sortedParams = new JsonObject(new TreeMap<>(newParams.getMap()));

    return DB.selectBySqlIdWithCache("sage", NS + "." + sqlId, sortedParams)
        .map(JsonArray::copy) // Important！Deep copy the array to avoid modifying the original data
        .compose((data) -> {
          if (params.containsKey("CurrencyTo") && params.containsKey("CurrencyDate")) {
            String currencyTo = params.getString("CurrencyTo");
            String currencyDate = params.getString("CurrencyDate");
            return CurrencyService.convertCurrency(data, currencyTo, currencyDate);
          } else {
            return Future.succeededFuture(data);
          }
        })
        .compose((data) -> {
          if (params.containsKey("SumGroupByFields") && params.containsKey("SumTargetFields")) {
            List<String> sumGroupBy = List.of(params.getString("SumGroupByFields").split(","));
            List<String> sumFields = List.of(params.getString("SumTargetFields").split(","));

            if (params.containsKey("CurrencyTo") && params.containsKey("CurrencyDate")) {
              String currencyTo = params.getString("CurrencyTo");
              return FS.vertx.executeBlocking(
                  () -> DataUtils.groupSum(data, sumGroupBy, sumFields, JsonObject.of("Currency", currencyTo)));
            } else {
              return FS.vertx.executeBlocking(() -> DataUtils.groupSum(data, sumGroupBy, sumFields, JsonObject.of()));
            }

          } else {
            return Future.succeededFuture(data);
          }
        });
  }
}