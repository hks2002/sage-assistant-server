/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 10:56:19                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-17 16:50:39                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.service.sage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import com.da.sage.assistant.utils.DataUtils;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class CostProfitService {
  private static final int MONEY_SCALE = 2;
  private static final RoundingMode HALF_UP = RoundingMode.HALF_UP;
  private final DataQueryService dqs = new DataQueryService();

  public Future<JsonArray> queryCostProfit(JsonObject params, String sqlId) {
    JsonObject soParams = params.copy();
    soParams.put("CurrencyDate", "OrderDate");

    return dqs.query(soParams, sqlId)
        .compose(soLines -> {
          JsonArray orderLineJson = new JsonArray();
          for (Object obj : soLines) {
            JsonObject row = (JsonObject) obj;
            orderLineJson.add(new JsonObject()
                .put("OrderSite", row.getString("OrderSite"))
                .put("OrderNO", row.getString("OrderNO"))
                .put("OrderLine", row.getValue("OrderLine"))
                .put("ProjectNO", row.getString("ProjectNO"))
                .put("OriProjectNO", row.getString("OriProjectNO"))
                .put("ProjectQty", row.getValue("ProjectQty"))
                .put("OrderStatus", row.getString("OrderStatus")));
          }

          JsonObject qtyParams = params.copy();
          qtyParams.remove("CurrencyTo");
          qtyParams.put("OrderLineJson", orderLineJson.encode());

          return dqs.query(qtyParams, "CostProfitMapper.PROVIDE_QTY")
              .compose(provideQty -> {
                String OrderSiteProjectNOJson = uniqueSiteProjectNO(provideQty).encode();
                JsonObject totalQtyParams = params.copy();
                totalQtyParams.remove("CurrencyTo");
                totalQtyParams.put("OrderSiteProjectNOJson", OrderSiteProjectNOJson);
                Future<JsonArray> f0 = dqs.query(totalQtyParams, "CostProfitMapper.PROJECT_TOTAL_QTY");

                JsonObject poParams = params.copy();
                poParams.put("OrderSiteProjectNOJson", OrderSiteProjectNOJson);
                poParams.put("CurrencyDate", "PurchaseDate");
                Future<JsonArray> f1 = dqs.query(poParams, "CostProfitMapper.PURCHASE_DETAILS");

                return Future.all(f0, f1)
                    .map(result -> mergeCost(params, soLines, provideQty, result.resultAt(0), result.resultAt(1)));
              });
        });
  }

  private JsonArray uniqueSiteProjectNO(JsonArray data) {
    JsonArray result = new JsonArray();
    LinkedHashSet<String> seen = new LinkedHashSet<>();

    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      String key = DataUtils.buildKey(row, "OrderSite", "ProjectNO");

      if (seen.add(key)) {
        JsonObject slim = new JsonObject();
        slim.put("OrderSite", row.getString("OrderSite"));
        slim.put("ProjectNO", row.getString("ProjectNO"));
        result.add(slim);
      }
    }
    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      String key = DataUtils.buildKey(row, "OrderSite", "OriProjectNO");
      if (seen.add(key)) {
        JsonObject slim = new JsonObject();
        // skip Z00001 etc. Only normal projectNO.
        if (row.getString("OriProjectNO").length() > 5) {
          slim.put("OrderSite", row.getString("OrderSite"));
          slim.put("ProjectNO", row.getString("OriProjectNO"));
        }
        result.add(slim);
      }
    }
    for (Object obj : data) {
      if (!(obj instanceof JsonObject)) {
        continue;
      }
      JsonObject row = (JsonObject) obj;
      String key = DataUtils.buildKey(row, "OrderSite", "ProvideProjectNO");
      if (seen.add(key)) {
        JsonObject slim = new JsonObject();
        // skip Z00001 etc. Only normal projectNO.
        if (row.getString("ProvideProjectNO").length() > 5) {
          slim.put("OrderSite", row.getString("OrderSite"));
          slim.put("ProjectNO", row.getString("ProvideProjectNO"));
        }
        result.add(slim);
      }
    }
    return result;
  }

  private void fillTotalQty(JsonArray provideQty, Map<String, Integer> totalQtyMap) {
    for (Object obj : provideQty) {
      if (!(obj instanceof JsonObject))
        continue;
      JsonObject pq = (JsonObject) obj;
      String key = DataUtils.buildKey(pq, "OrderSite", "ProvideProjectNO");
      pq.put("TotalQty", totalQtyMap.getOrDefault(key, 0));
    }
  }

  private List<JsonObject> findMatchedPo(
      Map<String, List<JsonObject>> poMap,
      String site,
      String... projectNOs) {
    LinkedHashSet<JsonObject> matchedPoSet = new LinkedHashSet<>();
    for (String proNo : projectNOs) {
      if (proNo == null || proNo.isEmpty()) {
        continue;
      }
      String pKey = site + ":" + proNo;
      List<JsonObject> found = poMap.get(pKey);
      if (found != null) {
        matchedPoSet.addAll(found);
      }
    }
    return matchedPoSet.isEmpty()
        ? Collections.emptyList()
        : new ArrayList<>(matchedPoSet);
  }

  private enum Mode {
    SUMMARY, DETAILS_AS_CHILD, DETAILS_AS_ROWS
  }

  private Mode resolveMode(JsonObject params) {
    boolean showDetails = params.getString("Details", "N").equals("Y");
    boolean detailsAsChild = params.getString("DetailsAsChild", "N").equals("Y");
    if (!showDetails) {
      return Mode.SUMMARY;
    }
    return detailsAsChild ? Mode.DETAILS_AS_CHILD : Mode.DETAILS_AS_ROWS;
  }

  private boolean isProductionPN(JsonObject so, JsonObject p) {
    String sPN = so.getString("PN");
    String pPN = p.getString("PurchasePN");
    String pPNDesc = p.getString("Description");
    return sPN.equals(pPN) || pPNDesc.contains(sPN);
  }

  private JsonArray mergeCost(
      JsonObject params,
      JsonArray soLines,
      JsonArray provideQty,
      JsonArray totalQty,
      JsonArray poLines) {

    Mode mode = resolveMode(params);
    log.debug("result mode: {}", mode);

    Map<String, List<JsonObject>> qtyMap = DataUtils.groupBy(provideQty, "OrderSite", "OrderNO", "OrderLine");
    Map<String, List<JsonObject>> poMap = DataUtils.groupBy(poLines, "PurchaseSite", "PurchaseProjectNO");
    Map<String, Integer> totalQtyMap = DataUtils.integerValues(totalQty, "TotalQty", "OrderSite", "ProjectNO");
    fillTotalQty(provideQty, totalQtyMap);

    JsonArray result = new JsonArray();

    for (Object obj : soLines) {
      JsonObject so = (JsonObject) obj;

      // 汇总模式：累加所有 provide 行的成本
      BigDecimal accCost = BigDecimal.ZERO;
      BigDecimal accCostWithTax = BigDecimal.ZERO;
      LinkedHashSet<String> accProvideProjectNOs = new LinkedHashSet<>();
      JsonArray accDetails = new JsonArray();

      // 根据sales查provide 行
      String soKey = DataUtils.buildKey(so, "OrderSite", "OrderNO", "OrderLine");
      List<JsonObject> provideRows = qtyMap.get(soKey);
      if (provideRows == null || provideRows.isEmpty()) { // 没有 provide 行，不应该发生这样的情况
        log.error("provideRows should never empty!: {}, {}", soKey, qtyMap);
        continue;
      }

      // 收集所有 provideProjectNO，用于判断是否需要补充 projectNO / oriProjectNO 的采购单
      LinkedHashSet<String> provideProjectNOs = new LinkedHashSet<>();
      for (Object o : provideRows) {
        JsonObject pq = (JsonObject) o;
        String ppNO = pq.getString("ProvideProjectNO");
        if (ppNO != null && !ppNO.isEmpty()) {
          provideProjectNOs.add(ppNO);
        }
      }

      for (JsonObject pq : provideRows) {
        String orderSite = so.getString("OrderSite");
        String projectNO = pq.getString("ProjectNO");
        String oriProjectNO = pq.getString("OriProjectNO");
        String provideProjectNO = pq.getString("ProvideProjectNO");
        Integer projectQty = so.getInteger("ProjectQty", 0);
        Integer provideQtyVal = pq.getInteger("ProvideQty", 0);
        Integer totalQtyVal = pq.getInteger("TotalQty", 0);

        // 如果通过PO+WO计算的总数为0，则用订单的数量作为总数
        // 还没采购成品，也没创建工包的时候会发生，售后经常这样，正常的订单还没处理也这样
        if (totalQtyVal == 0) {
          totalQtyVal = projectQty;
        }
        // (2) 分别查询三类采购单: provideProjectNO / projectNO / oriProjectNO
        // provideProjectNO 集合已包含的不再重复查询; projectNO 与 oriProjectNO 相同则只查一次
        List<JsonObject> providePo = findMatchedPo(poMap, orderSite, provideProjectNO);
        List<JsonObject> projectPo = provideProjectNOs.contains(projectNO)
            ? Collections.emptyList()
            : findMatchedPo(poMap, orderSite, projectNO);
        List<JsonObject> oriProjectPo = (provideProjectNOs.contains(oriProjectNO)
            || (oriProjectNO != null && oriProjectNO.equals(projectNO)))
                ? Collections.emptyList()
                : findMatchedPo(poMap, orderSite, oriProjectNO);

        // (3) 分别汇总三类金额
        BigDecimal provideAmtSum = BigDecimal.ZERO;
        BigDecimal provideAmtWithTaxSum = BigDecimal.ZERO;
        BigDecimal projectAmtSum = BigDecimal.ZERO;
        BigDecimal projectAmtWithTaxSum = BigDecimal.ZERO;
        BigDecimal oriProjectAmtSum = BigDecimal.ZERO;
        BigDecimal oriProjectAmtWithTaxSum = BigDecimal.ZERO;
        for (JsonObject po : providePo) {
          provideAmtSum = provideAmtSum.add(DataUtils.toBigDecimal(po.getValue("PurchaseAmount")));
          provideAmtWithTaxSum = provideAmtWithTaxSum.add(DataUtils.toBigDecimal(po.getValue("PurchaseAmountWithTax")));
        }
        for (JsonObject po : projectPo) {
          projectAmtSum = projectAmtSum.add(DataUtils.toBigDecimal(po.getValue("PurchaseAmount")));
          projectAmtWithTaxSum = projectAmtWithTaxSum.add(DataUtils.toBigDecimal(po.getValue("PurchaseAmountWithTax")));
        }
        for (JsonObject po : oriProjectPo) {
          oriProjectAmtSum = oriProjectAmtSum.add(DataUtils.toBigDecimal(po.getValue("PurchaseAmount")));
          oriProjectAmtWithTaxSum = oriProjectAmtWithTaxSum
              .add(DataUtils.toBigDecimal(po.getValue("PurchaseAmountWithTax")));
        }

        // provideProjectNO 比例: ProvideQty / TotalQty;
        // projectNO/oriProjectNO 比例: 直接按 projectQty (即 1, 不按 provideQty 分摊)
        float provideRatio;
        if (totalQtyVal == 0 || projectQty == 0 || provideQtyVal == 0) {
          log.error("{}: totalQty:{} projectQty:{} provideQty:{}", projectNO, totalQtyVal, projectQty, provideQtyVal);
          provideRatio = 0f;
        } else {
          provideRatio = (float) provideQtyVal / totalQtyVal;
        }

        // PROJECT: 用整个项目的成本(不折算成单个); PN: 折算成单个的成本
        boolean isProject = params.getString("CostType", "").equals("PROJECT");
        float provideRatioFinal = isProject ? provideRatio : (projectQty > 0 ? provideRatio / projectQty : 0f);
        float appendedRatio = isProject ? 1f : (projectQty > 0 ? 1f / projectQty : 0f);

        BigDecimal cost = provideAmtSum.multiply(BigDecimal.valueOf(provideRatioFinal))
            .add(projectAmtSum.multiply(BigDecimal.valueOf(appendedRatio)))
            .add(oriProjectAmtSum.multiply(BigDecimal.valueOf(appendedRatio)))
            .setScale(MONEY_SCALE, HALF_UP);
        BigDecimal costWithTax = provideAmtWithTaxSum.multiply(BigDecimal.valueOf(provideRatioFinal))
            .add(projectAmtWithTaxSum.multiply(BigDecimal.valueOf(appendedRatio)))
            .add(oriProjectAmtWithTaxSum.multiply(BigDecimal.valueOf(appendedRatio)))
            .setScale(MONEY_SCALE, HALF_UP);

        switch (mode) {
          case SUMMARY -> {
            accCost = accCost.add(cost);
            accCostWithTax = accCostWithTax.add(costWithTax);
            accProvideProjectNOs.add(provideProjectNO);
          }
          case DETAILS_AS_CHILD -> {
            accCost = accCost.add(cost);
            accCostWithTax = accCostWithTax.add(costWithTax);
            accProvideProjectNOs.add(provideProjectNO);

            for (JsonObject po : providePo) {
              accDetails.add(po.copy()
                  .put("ProvideQty", po.getInteger("PurchaseQty") * provideRatio));
            }
            for (JsonObject po : projectPo) {
              accDetails.add(po.copy()
                  .put("ProvideQty", po.getInteger("PurchaseQty") * 1f));
            }
            for (JsonObject po : oriProjectPo) {
              accDetails.add(po.copy()
                  .put("ProvideQty", po.getInteger("PurchaseQty") * 1f));
            }

          }
          case DETAILS_AS_ROWS -> {
            List<JsonObject> allMatchedPo = new ArrayList<>();
            allMatchedPo.addAll(providePo);
            allMatchedPo.addAll(projectPo);
            allMatchedPo.addAll(oriProjectPo);
            if (!allMatchedPo.isEmpty()) {
              for (JsonObject po : allMatchedPo) {
                boolean isSoPN = isProductionPN(so, po);
                result.add(po.copy()
                    .put("OrderSite", orderSite)
                    .put("OrderNO", so.getString("OrderNO"))
                    .put("OrderLine", so.getString("OrderLine"))
                    .put("OrderStatus", so.getString("OrderStatus"))
                    .put("ProjectNO", projectNO)
                    .put("OriProjectNO", oriProjectNO)
                    .put("ProvideProjectNO", provideProjectNO)
                    .put("ProjectQty", so.getInteger("ProjectQty"))
                    .put("ProvideQty", isSoPN ? provideQtyVal : "")
                    .put("ProvideTotalQty", isSoPN ? totalQtyVal : "")
                    .put("CostCurrency", params.getString("CurrencyTo"))
                    .put("Cost", cost)
                    .put("CostWithTax", costWithTax));
              }
            } else {
              result.add(new JsonObject()
                  .put("OrderSite", orderSite)
                  .put("OrderNO", so.getString("OrderNO"))
                  .put("OrderLine", so.getString("OrderLine"))
                  .put("OrderStatus", so.getString("OrderStatus"))
                  .put("ProjectNO", projectNO)
                  .put("OriProjectNO", oriProjectNO)
                  .put("ProvideProjectNO", provideProjectNO)
                  .put("ProjectQty", so.getInteger("ProjectQty"))
                  .put("ProvideQty", "")
                  .put("ProvideTotalQty", "")
                  .put("PurchaseSite", "")
                  .put("PurchaseProjectNO", "")
                  .put("PurchaseNO", "")
                  .put("PurchaseLine", "")
                  .put("PurchasePN", "")
                  .put("Description", "")
                  .put("PurchaseDate", "")
                  .put("SupplierCode", "")
                  .put("SupplierName", "")
                  .put("PurchaseQty", "")
                  .put("Unit", "")
                  .put("LineCurrency", "")
                  .put("LineNetPrice", "")
                  .put("LineAmount", "")
                  .put("LineAmountWithTax", "")
                  .put("Currency", "")
                  .put("PurchaseAmount", "")
                  .put("PurchaseAmountWithTax", "")
                  .put("Rate", "")
                  .put("CostCurrency", params.getString("CurrencyTo"))
                  .put("Cost", cost)
                  .put("CostWithTax", costWithTax));
            }
          }

        }
      }

      // 汇总模式 / 明细子行模式：provideRows 循环完后 add 一行
      switch (mode) {
        case SUMMARY -> result.add(so.copy()
            .put("ProvideProjectNO", String.join(", ", accProvideProjectNOs))
            .put("Cost", accCost.setScale(MONEY_SCALE, HALF_UP))
            .put("CostWithTax", accCostWithTax.setScale(MONEY_SCALE, HALF_UP))
            .put("details", new JsonArray())); // details 为空数组，避免前端报错
        case DETAILS_AS_CHILD -> result.add(so.copy()
            .put("ProvideProjectNO", String.join(", ", accProvideProjectNOs))
            .put("Cost", accCost.setScale(MONEY_SCALE, HALF_UP))
            .put("CostWithTax", accCostWithTax.setScale(MONEY_SCALE, HALF_UP))
            .put("details", accDetails));
        case DETAILS_AS_ROWS -> {
          /* 明细已作为独立行输出，无需汇总行 */ }
      }
    }

    return mode == Mode.DETAILS_AS_ROWS ? result : appendProfit(result);
  }

  private JsonArray appendProfit(JsonArray rows) {
    for (int i = 0; i < rows.size(); i++) {
      JsonObject r = rows.getJsonObject(i);
      BigDecimal sales = DataUtils.toBigDecimal(r.getValue("SalesAmount"));
      BigDecimal salesWithTax = DataUtils.toBigDecimal(r.getValue("SalesAmountWithTax"));
      BigDecimal cost = DataUtils.toBigDecimal(r.getValue("Cost"));
      BigDecimal costWithTax = DataUtils.toBigDecimal(r.getValue("CostWithTax"));

      r.put("Profit", sales.subtract(cost).setScale(MONEY_SCALE, HALF_UP));
      r.put("ProfitWithTax", salesWithTax.subtract(costWithTax).setScale(MONEY_SCALE, HALF_UP));
      r.put("ProfitRate", cost.compareTo(BigDecimal.ZERO) != 0
          ? sales.divide(cost, MONEY_SCALE, HALF_UP)
          : BigDecimal.ZERO);
    }
    return rows;
  }

}