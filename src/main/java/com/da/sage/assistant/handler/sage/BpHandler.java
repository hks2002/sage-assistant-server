/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-12-14 09:55:43                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-14 11:53:07                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant.handler.sage;

import io.vertx.ext.web.RoutingContext;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class BpHandler extends DataQueryHandler {
  public void bpCountry(RoutingContext ctx) {
    queryArray(ctx, "BpLocationMapper.BP_COUNTRY");
  }

  public void bpUsState(RoutingContext ctx) {
    queryArray(ctx, "BpLocationMapper.BP_US_STATE");
  }

  public void bpCity(RoutingContext ctx) {
    queryArray(ctx, "BpLocationMapper.BP_CITY");
  }

  public void bpCustomerCategory(RoutingContext ctx) {
    queryArray(ctx, "BpCustomerMapper.BP_CUSTOMER_CATEGORY");
  }

  public void bpCustomerType(RoutingContext ctx) {
    queryArray(ctx, "BpCustomerMapper.BP_CUSTOMER_TYPE");
  }

  public void bpCustomerGeoRegion(RoutingContext ctx) {
    queryArray(ctx, "BpCustomerMapper.BP_CUSTOMER_GEO_REGION");
  }

  public void bpCustomerFindByLike(RoutingContext ctx) {
    queryArray(ctx, "BpCustomerMapper.BP_CUSTOMER_FIND_BY_LIKE");
  }

  public void bpCustomerInfo(RoutingContext ctx) {
    queryArray(ctx, "BpCustomerMapper.BP_CUSTOMER_INFO");
  }

  public void bpSupplierCategory(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_CATEGORY");
  }

  public void bpSupplierType(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_TYPE");
  }

  public void bpSupplierSubType(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_SUB_TYPE");
  }

  public void bpSupplierGeoRegion(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_GEO_REGION");
  }

  public void bpSupplierFindByLike(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_FIND_BY_LIKE");
  }

  public void bpSupplierInfo(RoutingContext ctx) {
    queryArray(ctx, "BpSupplierMapper.BP_SUPPLIER_INFO");
  }
}