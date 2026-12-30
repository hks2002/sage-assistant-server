/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:50                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-24 01:58:24                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.router.subRouter;

import com.da.sage.assistant.handler.sa.DataQueryHandler;
import com.da.sage.assistant.handler.sage.BpHandler;
import com.da.sage.assistant.handler.sage.CommonHandler;
import com.da.sage.assistant.handler.sage.DataQueryBatchHandler;
import com.da.sage.assistant.handler.sage.DeliveryHandler;
import com.da.sage.assistant.handler.sage.FinanceHandler;
import com.da.sage.assistant.handler.sage.PnHandler;
import com.da.sage.assistant.handler.sage.PurchaseHandler;
import com.da.sage.assistant.handler.sage.QcHandler;
import com.da.sage.assistant.handler.sage.SageDevHandler;
import com.da.sage.assistant.handler.sage.SalesHandler;
import com.da.sage.assistant.handler.sage.StockHandler;

import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class DataQueryRouter {
  public static Router create(Vertx vertx) {
    Router router = Router.router(vertx);

    DataQueryHandler dqu = new DataQueryHandler();
    CommonHandler cm = new CommonHandler();
    PnHandler pn = new PnHandler();
    SalesHandler sa = new SalesHandler();
    DeliveryHandler de = new DeliveryHandler();
    PurchaseHandler pu = new PurchaseHandler();
    BpHandler bp = new BpHandler();
    QcHandler qc = new QcHandler();
    StockHandler st = new StockHandler();
    FinanceHandler fin = new FinanceHandler();
    SageDevHandler sd = new SageDevHandler();
    DataQueryBatchHandler dqsb = new DataQueryBatchHandler();

    router.post("/query-test").handler(dqu::test);
    router.get("/data-source").handler(dqu::source);
    router.get("/u/:db/:data_code").handler(dqu::query);

    router.get("/b/sales-order").handler(dqsb::salesOrderBatch);
    router.get("/b/sales-order-cost").handler(dqsb::salesOrderCostBatch);
    router.get("/b/sales-quote").handler(dqsb::salesQuoteBatch);
    router.get("/b/project-profit").handler(dqsb::projectProfitBatch);
    router.get("/b/purchase-order").handler(dqsb::purchaseOrderBatch);
    router.get("/b/account-entry").handler(dqsb::accountEntryBatch);
    router.get("/b/download-file").handler(dqsb::downloadBatchFile);

    router.get("/s/sage-tables").handler(sd::tables);
    router.get("/s/sage-tables-cnt").handler(sd::tablesCnt);
    router.get("/s/sage-table-fields").handler(sd::tableFields);
    router.get("/s/sage-table-fields-cnt").handler(sd::tableFieldsCnt);
    router.get("/s/sage-table-indexes").handler(sd::tableIndexes);
    router.get("/s/sage-table-indexes-cnt").handler(sd::tableIndexesCnt);
    router.get("/s/sage-menus").handler(sd::menus);
    router.get("/s/sage-menus-cnt").handler(sd::menusCnt);

    router.get("/s/all-sites").handler(cm::allSites);
    router.get("/s/so-by-like").handler(cm::soFindByLike);
    router.get("/s/project-by-like").handler(cm::projectFindByLike);

    router.get("/s/pn-by-like").handler(pn::pnFindByLike);
    router.get("/s/pn-industrialization").handler(pn::pnIndustrialization);
    router.get("/s/pn-all-pn-in-root").handler(pn::pnAllPnInRoot);
    router.get("/s/pn-stock-info").handler(st::pnStockInfo);
    router.get("/s/pn-option-pn").handler(pn::pnOptionPN);
    router.get("/s/pn-option-pn-short").handler(pn::pnOptionPNShort);
    router.get("/s/pn-program").handler(pn::pnProgram);
    router.get("/s/pn-family").handler(pn::pnFamily);
    router.get("/s/pn-group1").handler(pn::pnGroup1);
    router.get("/s/pn-group2").handler(pn::pnGroup2);
    router.get("/s/pn-group3").handler(pn::pnGroup3);

    router.get("/s/stock-history").handler(st::stockHistory);
    router.get("/s/stock-history-cnt").handler(st::stockHistoryCnt);
    router.get("/s/stock-summary").handler(st::stockSummary);

    router.get("/s/sales-delivery").handler(sa::salesDelivery);
    router.get("/s/sales-order").handler(sa::salesOrder);
    router.get("/s/sales-quote").handler(sa::salesQuote);
    router.get("/s/sales-order-cost").handler(sa::salesOrderCost);
    router.get("/s/sales-order-line-amount-sum").handler(sa::salesOrderLineAmountSum);
    router.get("/s/sales-order-line-count-sum").handler(sa::salesOrderLineCountSum);
    router.get("/s/sales-order-line-amount-top-n").handler(sa::salesOrderLineAmountTopN);
    router.get("/s/sales-order-line-count-top-n").handler(sa::salesOrderLineCountTopN);
    router.get("/s/sales-order-line-otd").handler(sa::salesOrderLineOTD);
    router.get("/s/sales-order-line-dod").handler(sa::salesOrderLineDOD);
    router.get("/s/sales-order-line-details").handler(sa::salesOrderLineDetails);
    router.get("/s/sales-order-line-details-cnt").handler(sa::salesOrderLineDetailsCnt);

    router.get("/s/delivery-line-amount-sum").handler(de::deliveryLineAmountSum);
    router.get("/s/delivery-line-count-sum").handler(de::deliveryLineCountSum);
    router.get("/s/delivery-line-amount-top-n").handler(de::deliveryLineAmountTopN);
    router.get("/s/delivery-line-count-top-n").handler(de::deliveryLineCountTopN);
    router.get("/s/delivery-line-details").handler(de::deliveryLineDetails);
    router.get("/s/delivery-line-details-cnt").handler(de::deliveryLineDetailsCnt);
    router.get("/s/delivery-pack-line-count-sum").handler(de::packLineCountSum);
    router.get("/s/delivery-pack-line-count-top-n").handler(de::packLineCountTopN);
    router.get("/s/delivery-pack-line-details").handler(de::packLineDetails);
    router.get("/s/delivery-pack-line-details-cnt").handler(de::packLineDetailsCnt);

    router.get("/s/project-profit").handler(sa::projectProfit);
    router.get("/s/project-profit-cnt").handler(sa::projectProfitCnt);

    router.get("/s/representative-by-like").handler(cm::representativeFindByLike);
    router.get("/s/buyer-by-like").handler(cm::buyerFindByLike);
    router.get("/s/logistics-operator-by-like").handler(cm::logisticsOperatorFindByLike);
    router.get("/s/accountant-by-like").handler(cm::accountantByLike);
    router.get("/s/developer-by-like").handler(cm::developerFindByLike);

    router.get("/s/purchase-order").handler(pu::purchaseOrder);
    router.get("/s/purchase-receive").handler(pu::purchaseReceive);
    router.get("/s/purchase-order-line-amount-sum").handler(pu::purchaseOrderLineAmountSum);
    router.get("/s/purchase-order-line-count-sum").handler(pu::purchaseOrderLineCountSum);
    router.get("/s/purchase-order-line-amount-top-n").handler(pu::purchaseOrderLineAmountTopN);
    router.get("/s/purchase-order-line-count-top-n").handler(pu::purchaseOrderLineCountTopN);
    router.get("/s/purchase-order-line-otd").handler(pu::purchaseOrderLineOTD);
    router.get("/s/purchase-order-line-dod").handler(pu::purchaseOrderLineDOD);
    router.get("/s/purchase-order-line-details").handler(pu::purchaseOrderLineDetails);
    router.get("/s/purchase-order-line-details-cnt").handler(pu::purchaseOrderLineDetailsCnt);

    router.get("/s/bp-country").handler(bp::bpCountry);
    router.get("/s/bp-us-state").handler(bp::bpUsState);
    router.get("/s/bp-city").handler(bp::bpCity);

    router.get("/s/bp-customer-category").handler(bp::bpCustomerCategory);
    router.get("/s/bp-customer-type").handler(bp::bpCustomerType);
    router.get("/s/bp-customer-geo-region").handler(bp::bpCustomerGeoRegion);
    router.get("/s/bp-customer-by-like").handler(bp::bpCustomerFindByLike);
    router.get("/s/bp-customer-info").handler(bp::bpCustomerInfo);

    router.get("/s/bp-supplier-category").handler(bp::bpSupplierCategory);
    router.get("/s/bp-supplier-type").handler(bp::bpSupplierType);
    router.get("/s/bp-supplier-sub-type").handler(bp::bpSupplierSubType);
    router.get("/s/bp-supplier-geo-region").handler(bp::bpSupplierGeoRegion);
    router.get("/s/bp-supplier-by-like").handler(bp::bpSupplierFindByLike);
    router.get("/s/bp-supplier-info").handler(bp::bpSupplierInfo);

    router.get("/s/qc-by-like").handler(qc::ncQC);
    router.get("/s/nc-type").handler(qc::ncType);
    router.get("/s/nc-category").handler(qc::ncCategory);
    router.get("/s/nc-line-details").handler(qc::ncLineDetails);
    router.get("/s/nc-line-details-cnt").handler(qc::ncLineDetailsCnt);
    router.get("/s/nc-line-count-sum").handler(qc::ncLineCountSum);
    router.get("/s/nc-line-count-top-n").handler(qc::ncLineCountTopN);
    router.get("/s/nc-yield-by-target").handler(qc::ncYieldByTarget);

    router.get("/s/finance-account-entry").handler(fin::accountEntry);
    router.get("/s/finance-account-entry-cnt").handler(fin::accountEntryCnt);

    return router;
  }
}