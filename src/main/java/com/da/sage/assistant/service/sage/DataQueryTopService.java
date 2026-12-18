/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:20:40                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 13:12:40                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sage;

import com.da.sage.assistant.serviceStatic.FS;
import com.da.sage.assistant.utils.DataUtils;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryTopService {
  private static final DataQuerySumService sumService = new DataQuerySumService();

  /**
   * Query Sage data via mapper, delegate to {@link DataQuerySumService#querySum}
   * then
   * pick
   * the Top N.
   * <p>
   * Special params (stripped before SQL execution, used for post-processing
   * only):
   * <ul>
   * <li>{@code SortByField} — field to rank by</li>
   * <li>{@code TopN} — how many rows to keep (default 10)</li>
   * <li>{@code Ascending} — {@code "Y"} for ascending, otherwise descending</li>
   * </ul>
   *
   * @param params Query parameters plus optional TopN controls
   * @param sqlId  Mapper sqlId under namespace
   *               {@code com.da.sage.assistant.mapper.sage}
   * @return A future completed with the top-N sorted result rows
   */
  public Future<JsonArray> queryTopN(JsonObject params, String sqlId) {
    // ignore the SortByField,TopN, Ascending
    JsonObject newParams = params.copy();
    newParams.remove("SortByField");
    newParams.remove("TopN");
    newParams.remove("Ascending");

    return sumService.querySum(newParams, sqlId)
        .map(JsonArray::copy) // Important！Deep copy the array to avoid modifying the original data
        .compose((data) -> params.containsKey("SortByField")
            ? FS.vertx.executeBlocking(() -> DataUtils.topN(data, params.getString("SortByField"),
                Integer.parseInt(params.getString("TopN", "10")),
                "Y".equals(params.getString("Ascending", "N"))))
            : Future.succeededFuture(data));
  }
}