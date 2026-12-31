/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 11:00:50                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-24 00:06:50                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import com.da.sage.assistant.service.sage.CostProfitService;
import com.da.sage.assistant.service.sage.DataQueryService;
import com.da.sage.assistant.serviceStatic.REQUEST;
import com.da.sage.assistant.serviceStatic.RESPONSE;
import com.da.sage.assistant.serviceStatic.TOKEN;
import com.da.sage.assistant.utils.DataUtils;

import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryBatchHandler {
  private DataQueryService dqs = new DataQueryService();
  private CostProfitService cps = new CostProfitService();

  public void salesOrderBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "OrderDate");
    RESPONSE.responseString(ctx, dqs.query(params, "SalesOrderMapper.SALES_ORDER_OF_PN").map(DataUtils::batchValue));
  }

  public void salesQuoteBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "QuoteDate");
    RESPONSE.responseString(ctx, dqs.query(params, "SalesQuoteMapper.SALES_QUOTE_OF_PN").map(DataUtils::batchValue));
  }

  public void purchaseOrderBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "PurchaseOrderDate");
    RESPONSE.responseString(ctx,
        dqs.query(params, "PurchaseOrderMapper.PURCHASE_ORDER_OF_PN").map(DataUtils::batchValue));
  }

  public void accountEntryBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseString(ctx,
        dqs.query(params, "FinanceMapper.ACCOUNT_ENTRY").map(DataUtils::batchValue));
  }

  public void salesOrderCostBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseString(ctx,
        cps.queryCostProfit(params, "CostProfitMapper.SALES_ORDER_LINES_OF_PN").map(DataUtils::batchValue));
  }

  public void projectProfitBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseString(ctx,
        cps.queryCostProfit(params, "CostProfitMapper.SALES_ORDER_LINES_OF_PROJECT").map(DataUtils::batchValue));
  }

  public void downloadBatchFile(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    String loginName = REQUEST.getLoginName(ctx);
    Integer userId = REQUEST.getUserId(ctx);

    String fileName = params.getString("fileName");

    if (fileName == null || fileName.isBlank() || fileName.contains("..") || fileName.startsWith("/")) {
      ctx.response().setStatusCode(403).end("forbidden");
      return;
    }

    if (loginName == null || loginName.isBlank()) {
      RESPONSE.unauthorized(ctx, "Missing login name");
      return;
    }

    JsonObject tokenParams = new JsonObject()
        .put("login_name", loginName)
        .put("token_name", fileName)
        .put("ttl_days", 30)
        .put("create_by", userId);

    TOKEN.create(tokenParams)
        .onComplete(ar -> {
          if (ar.failed()) {
            log.error("downloadBatchFile create token failed, login_name={}, cause={}",
                loginName, ar.cause().getMessage());
            RESPONSE.internalError(ctx, "Create token failed");
            return;
          }

          writeBatchFile(ctx, fileName, ar.result());
        });
  }

  private void writeBatchFile(RoutingContext ctx, String fileName, JsonObject token) {
    var req = ctx.request();
    var resp = ctx.response();
    resp.putHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");

    try (InputStream fis = getClass().getClassLoader().getResourceAsStream("batch/" + fileName);
        Workbook wb = WorkbookFactory.create(fis)) {

      String scheme = req.scheme();
      String host = req.getHeader("Host");
      String baseUrl = scheme + "://" + host;
      String tokenVal = token.getString("token");
      String expireAt = token.getString("expires_at");

      // 找名为 "Data" 的 Sheet
      Sheet sheet = wb.getSheet("Data");
      // row index 0, cell index 0
      if (sheet != null) {
        // B1
        Row row = sheet.getRow(0);
        Cell cell = row.getCell(1);
        cell.setCellValue(baseUrl);

        // D1
        row = sheet.getRow(0);
        cell = row.getCell(3);
        cell.setCellValue(tokenVal);

        // D2
        row = sheet.getRow(1);
        cell = row.getCell(3);
        cell.setCellValue(expireAt);
      }

      // 写到内存再发送，不写回磁盘避免文件锁
      try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
        wb.write(baos);
        resp.end(Buffer.buffer(baos.toByteArray()));
      }
    } catch (Exception e) {
      log.warn("downloadBatchFile failed, fileName={}, cause={}", fileName, e);
      if (!resp.ended()) {
        resp.setStatusCode(404).end("file not found");
      }
    }
  }

}