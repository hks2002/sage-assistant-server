/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:11:32                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 10:11:33                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sa;

import com.da.sage.assistant.db.DB;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class MapperService {
  private static final String NS = "com.da.sage.assistant.mapper.sa";

  /**
   * Insert a record via mapper, sqlId: `{target}_Insert`
   *
   * @param target Mapper name with id prefix, eg: UserMapper.user
   * @param params Query / insert parameters
   * @return A future completed with the affected row count
   */
  public static Future<Long> insert(String target, JsonObject params) {
    return DB.insertBySqlId("sa", NS + "." + target + "_Insert", params);
  }

  /**
   * Update records via mapper, sqlId: `{target}_Update`
   *
   * @param target Mapper name with id prefix, eg: UserMapper.user
   * @param params Query / update parameters
   * @return A future completed with the affected row count
   */
  public static Future<Long> update(String target, JsonObject params) {
    return DB.updateBySqlId("sa", NS + "." + target + "_Update", params);
  }

  /**
   * Delete records via mapper, sqlId: `{target}_Delete`
   *
   * @param target Mapper name with id prefix, eg: UserMapper.user
   * @param params Query / delete parameters
   * @return A future completed with the affected row count
   */
  public static Future<Long> delete(String target, JsonObject params) {
    return DB.deleteBySqlId("sa", NS + "." + target + "_Delete", params);
  }

  /**
   * Query a page of data plus total count via mapper, sqlId: `{target}_Query` /
   * `{target}_QueryCnt`
   *
   * @param target Mapper name with id prefix, eg: UserMapper.user
   * @param params Query parameters
   * @return A future completed with `{"data": [...], "total": N}`
   */
  public static Future<JsonObject> query(String target, JsonObject params) {
    Future<JsonArray> f1 = DB.selectBySqlIdWithCache("sa", NS + "." + target + "_Query", params);
    Future<JsonArray> f2 = DB.selectBySqlIdWithCache("sa", NS + "." + target + "_QueryCnt", params);

    return Future.all(f1, f2).map(val -> {
      JsonArray data = val.resultAt(0);
      JsonArray cnt = val.resultAt(1);
      Integer total = cnt.getJsonObject(0).getInteger("total");
      JsonObject dataWithTotal = JsonObject.of("data", data, "total", total);
      return (dataWithTotal);
    });
  }

  /**
   * Query total count only via mapper, sqlId: `{target}_QueryCnt`
   *
   * @param target Mapper name with id prefix, eg: UserMapper.user
   * @param params Query parameters
   * @return A future completed with the total row count
   */
  public static Future<Long> queryCnt(String target, JsonObject params) {
    return DB.selectBySqlId("sa", NS + "." + target + "_QueryCnt", params)
        .map(val -> val.getJsonObject(0).getLong("total"));
  }
}
