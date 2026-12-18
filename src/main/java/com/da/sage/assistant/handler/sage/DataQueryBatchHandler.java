/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 11:00:50                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-17 20:16:17                                                                        *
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
import com.da.sage.assistant.utils.DataUtils;

import io.vertx.core.buffer.Buffer;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryBatchHandler {
  private DataQueryService dqs = new DataQueryService();
  private CostProfitService cps = new CostProfitService();

  /**
   * Batch query sales orders of part numbers.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void salesOrderBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "OrderDate");
    RESPONSE.responseString(ctx, dqs.query(params, "SalesOrderMapper.SALES_ORDER_OF_PN").map(DataUtils::batchValue));
  }

  /**
   * Batch query sales quotes of part numbers.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void salesQuoteBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "QuoteDate");
    RESPONSE.responseString(ctx, dqs.query(params, "SalesQuoteMapper.SALES_QUOTE_OF_PN").map(DataUtils::batchValue));
  }

  /**
   * Batch query purchase orders of part numbers.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void purchaseOrderBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    params.put("CurrencyDate", "PurchaseOrderDate");
    RESPONSE.responseString(ctx,
        dqs.query(params, "PurchaseOrderMapper.PURCHASE_ORDER_OF_PN").map(DataUtils::batchValue));
  }

  /**
   * Batch query sales order costs.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void salesOrderCostBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseString(ctx,
        cps.queryCostProfit(params, "CostProfitMapper.SALES_ORDER_LINES_OF_PN").map(DataUtils::batchValue));
  }

  /**
   * Batch query project profits.
   *
   * @param ctx Vert.x routing context (query string → params; writes JSON
   *            response)
   */
  public void projectProfitBatch(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    RESPONSE.responseString(ctx,
        cps.queryCostProfit(params, "CostProfitMapper.SALES_ORDER_LINES_OF_PROJECT").map(DataUtils::batchValue));
  }

  /**
   * Download a generated batch Excel file.
   *
   * @param ctx Vert.x routing context (query string → params; writes file
   *            response)
   */
  public void downloadBatchFile(RoutingContext ctx) {
    JsonObject params = REQUEST.getQueryJson(ctx);
    String fileName = params.getString("fileName");

    if (fileName.contains("..") || fileName.startsWith("/")) {
      ctx.response().setStatusCode(403).end("forbidden");
      return;
    }
    var req = ctx.request();
    var resp = ctx.response();
    resp.putHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");

    try (InputStream fis = getClass().getClassLoader().getResourceAsStream("batch/" + fileName);
        Workbook wb = WorkbookFactory.create(fis)) {

      String scheme = req.getHeader("X-Forwarded-Proto");
      if (scheme == null || scheme.isBlank()) {
        scheme = req.scheme();
      }
      String host = req.getHeader("X-Forwarded-Host");
      if (host == null || host.isBlank()) {
        host = req.getHeader("Host");
      }

      String baseUrl = scheme + "://" + host;

      // 找名为 "Data" 的 Sheet
      Sheet sheet = wb.getSheet("Data");
      // B1 单元格 = row index 0, cell index 1
      Row row = sheet.getRow(0);
      Cell cell = row.getCell(1);
      cell.setCellValue(baseUrl);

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