/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-21 01:00:00                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-21 01:00:00                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;

import lombok.extern.log4j.Log4j2;

@Log4j2
public class TestExcel {

  /**
   * 验证 poi-ooxml 可用：能加载 .xlsx 模板、改写单元格并写回，再重新读取校验。
   * 对应 DataQueryBatchHandler.downloadBatchFile 的场景（修改 "Data" 表的 B1 单元格）。
   */
  @Test
  public void testRewriteBatchXlsx() throws Exception {
    String resource = "batch/Batch_Order_Profit.xlsx";
    String newBaseUrl = "https://example.com/rewritten";

    byte[] rewritten;
    try (InputStream fis = getClass().getClassLoader().getResourceAsStream(resource);
        Workbook wb = WorkbookFactory.create(fis)) {

      assertNotNull(wb, "workbook should be loaded from " + resource);

      Sheet sheet = wb.getSheet("Data");
      assertNotNull(sheet, "'Data' sheet should exist");

      Row row = sheet.getRow(0);
      assertNotNull(row, "row 0 should exist");

      Cell cell = row.getCell(1);
      if (cell == null) {
        cell = row.createCell(1);
      }
      cell.setCellValue(newBaseUrl);

      try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
        wb.write(baos);
        rewritten = baos.toByteArray();
      }
    }

    assertTrue(rewritten.length > 0, "rewritten bytes should not be empty");

    // 重新加载改写后的内容，确认 .xlsx 可被再次解析且改写已生效
    try (InputStream in = new ByteArrayInputStream(rewritten);
        Workbook wb = WorkbookFactory.create(in)) {
      Sheet sheet = wb.getSheet("Data");
      assertNotNull(sheet, "'Data' sheet should exist after rewrite");
      assertEquals(newBaseUrl, sheet.getRow(0).getCell(1).getStringCellValue(),
          "B1 cell should hold the rewritten value");
    }

    log.info("Rewrite {} ok, size={} bytes", resource, rewritten.length);
  }
}