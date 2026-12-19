/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:13:08                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:13:09                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sage;

import java.util.TreeMap;

import com.da.sage.assistant.db.DB;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryService {
  private static final String NS = "com.da.sage.assistant.mapper.sage";

  /**
   * Query Sage data via mapper with optional on-the-fly currency conversion.
   * <p>
   * When {@code params} contains both {@code CurrencyTo} and
   * {@code CurrencyDate}, every monetary
   * field in the returned rows is converted using {@link CurrencyService}.
   * Otherwise the raw
   * values from the database are returned.
   *
   * @param params Query parameters, may include {@code CurrencyTo} and
   *               {@code CurrencyDate}
   * @param sqlId  Mapper sqlId under namespace
   *               {@code com.da.sage.assistant.mapper.sage}
   * @return A future completed with the result rows (possibly currency-converted)
   */
  public Future<JsonArray> query(JsonObject params, String sqlId) {
    JsonObject newParams = params.copy();
    newParams.remove("CurrencyTo");
    newParams.remove("CurrencyDate");
    JsonObject sortedParams = new JsonObject(new TreeMap<>(newParams.getMap()));

    return DB.selectBySqlIdWithCache("sage", NS + "." + sqlId, sortedParams)
        .map(JsonArray::copy)
        .compose((data) -> {
          if (params.containsKey("CurrencyTo") && params.containsKey("CurrencyDate")) {
            String currencyTo = params.getString("CurrencyTo");
            String currencyDate = params.getString("CurrencyDate");

            return CurrencyService.convertCurrency(data, currencyTo, currencyDate);
          } else {
            return Future.succeededFuture(data);
          }
        });
  }

}