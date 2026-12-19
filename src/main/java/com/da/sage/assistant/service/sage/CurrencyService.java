package com.da.sage.assistant.service.sage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.da.sage.assistant.db.DB;
import com.github.benmanes.caffeine.cache.AsyncLoadingCache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.vertx.core.Future;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class CurrencyService {
  private static final String NS = "com.da.sage.assistant.mapper.sage";
  // @formatter:off
  public static final Set<String> CURRENCY_RELATED_TARGET = Set.of(
      "NetPrice",
      "ProvideAmount", "ProvideAmountWithTax",
      "ProvideCost", "ProvideCostWithTax",
      "SalesAmount", "SalesAmountWithTax",
      "DeliveryAmount", "DeliveryAmountWithTax",
      "PurchaseAmount", "PurchaseAmountWithTax",
      "Cost", "CostWithTax",
      "Profit","ProfitWithTax"
  );
  // @formatter:on

  private static AsyncLoadingCache<String, Float> cache = Caffeine.newBuilder()
      .buildAsync((k, exec) -> {
        return getRate(k).toCompletionStage()
            .toCompletableFuture();
      });

  /**
   * Get currency rate
   *
   * @param key RMBUSD2010-10-10, if not find, return 0
   * @return
   */
  public static Future<Float> getRate(String key) {
    if (key.length() != 16) {
      log.warn("key: {} is not valid", key);
      return Future.succeededFuture(0.0f);
    }

    String sour = key.substring(0, 3);
    if ("CNY".equals(sour)) {
      sour = "RMB";
    }
    String dest = key.substring(3, 6);
    if ("CNY".equals(dest)) {
      dest = "RMB";
    }

    String date = key.substring(6, 16);

    if (sour.equals(dest)) {
      return Future.succeededFuture(1.0f);
    }

    return getRate(sour, dest, date);
  }

  /**
   * Get currency rate, try exactly date rate first, then use USD convert, then
   * avg rate, if not find, return 0
   *
   * @param sour
   * @param dest
   * @param date
   * @return
   */
  public static Future<Float> getRate(String sour, String dest, String date) {
    return getDateRate(sour, dest, date)
        .recover(e1 -> getAvgRate(sour, dest, date)
            .recover((e2) -> getDateRateByUSD(sour, dest, date)
                .recover(e3 -> Future.succeededFuture(0.0f))));
  }

  public static Future<Float> getDateRate(String sour, String dest, String date) {
    JsonObject params = JsonObject.of("Sour", sour, "Dest", dest, "Date", date);
    log.debug("getDateRate: {}", params);

    var f1 = DB.selectBySqlId("sage", NS + "." + "CurrencyMapper.CURRENCY_RATE_HISTORY_ONE_DAY", params);

    return f1.compose(val -> {
      if (val.size() == 0) {
        return Future.failedFuture("Currency rate not found: " + sour + dest + date);
      } else {
        Float rate = val.getJsonObject(0).getFloat("Rate");
        return Future.succeededFuture(rate);
      }
    });
  }

  public static Future<Float> getAvgRate(String sour, String dest, String date) {
    JsonObject params = JsonObject.of("Date", "2020-01-01", "Bottom", 0.1, "Top", 0.9);
    log.debug("getAvgRate: {}", params);
    var f1 = DB.selectBySqlId("sage", NS + "." + "CurrencyMapper.CURRENCY_RATE_HISTORY_AVG_NORMAL", params);

    return f1.compose(val -> {
      Float rate = 0.0f;

      for (int i = 0; i < val.size(); i++) {
        JsonObject item = val.getJsonObject(i);
        String Sour = item.getString("Sour");
        String Dest = item.getString("Dest");

        if (Sour.equals(sour) && Dest.equals(dest)) {
          rate = item.getFloat("AvgNormalRate");
          break;
        }
      }

      if (rate.equals(0.0f)) {
        return Future.failedFuture("Currency rate not found");
      } else {
        return Future.succeededFuture(rate);
      }
    });

  }

  public static Future<Float> getDateRateByUSD(String sour, String dest, String date) {
    log.debug("getDateRateByUSD: {}", sour + dest + date);
    Future<Float> f1 = getCacheRate(sour + "USD" + date);
    Future<Float> f2 = getCacheRate("USD" + dest + date);

    return Future.all(f1, f2)
        .compose(val -> {
          Float rate1 = val.resultAt(0);
          Float rate2 = val.resultAt(1);

          if (rate1 == null || rate2 == null) {
            return Future.failedFuture("Currency rate not found: " + sour + dest + date);
          }
          Float finalRate = rate1 * rate2;
          return Future.succeededFuture(finalRate);
        });
  }

  /**
   * Get history currency rate from cache.
   *
   * @param key RMBUSD2010-10-10, if not find, return 0
   * @return
   */
  public static Future<Float> getCacheRate(String key) {
    return Future.fromCompletionStage(cache.get(key));
  }

  public static Future<Void> initHistoryRate() {
    return DB
        .selectBySqlId("sage", NS + "." + "CurrencyMapper.CURRENCY_RATE_HISTORY", JsonObject.of("Date", "2000-01-01"))
        .map(val -> {
          List<JsonObject> rows = new ArrayList<>();
          for (int i = 0; i < val.size(); i++) {
            rows.add(val.getJsonObject(i));
          }
          rows.sort((a, b) -> {
            int c = a.getString("Sour").compareTo(b.getString("Sour"));
            if (c != 0)
              return c;
            c = a.getString("Dest").compareTo(b.getString("Dest"));
            if (c != 0)
              return c;
            return a.getString("StartDate").compareTo(b.getString("StartDate"));
          });

          LocalDate defaultEnd = LocalDate.now(ZoneOffset.ofHours(14)).plusDays(1);

          for (int i = 0; i < rows.size(); i++) {
            JsonObject item = rows.get(i);
            String Sour = item.getString("Sour");
            String Dest = item.getString("Dest");
            String StartDate = item.getString("StartDate");
            Float rate = item.getFloat("Rate");

            LocalDate StartLocalDate = LocalDate.parse(StartDate);
            LocalDate EndLocalDate;
            if (i + 1 < rows.size()) {
              JsonObject next = rows.get(i + 1);
              if (Sour.equals(next.getString("Sour")) && Dest.equals(next.getString("Dest"))) {
                EndLocalDate = LocalDate.parse(next.getString("StartDate"));
              } else {
                EndLocalDate = defaultEnd;
              }
            } else {
              EndLocalDate = defaultEnd;
            }

            while (StartLocalDate.isBefore(EndLocalDate)) {
              cache.put(Sour + Dest + StartLocalDate.format(DateTimeFormatter.ISO_DATE),
                  CompletableFuture.completedFuture(rate));
              StartLocalDate = StartLocalDate.plusDays(1);
            }
          }
          log.info("History Currency Rates {}", cache.asMap().size());
          return null;
        });
  }

  /**
   * Converts currency amounts in the data to the target currency, updating all
   * currency-related fields.
   *
   * @param data       the data array to convert, each record must contain a
   *                   Currency field and the specified date field
   * @param currencyTo the target currency
   * @param DateName   the date field name used to construct the rate lookup key
   * @return a Future containing the converted data, or a failed Future with the
   *         error message on failure
   */
  public static Future<JsonArray> convertCurrency(JsonArray data, String currencyTo, String DateName) {
    try {
      List<Future<Float>> rates = new ArrayList<>();
      // Step 1: iterate through all records and fetch the exchange rate for each
      for (int i = 0; i < data.size(); i++) {
        JsonObject record = data.getJsonObject(i);
        String currencyInRecord = record.getString("Currency");

        if (!currencyInRecord.equals(currencyTo)) {
          String key = currencyInRecord + currencyTo + record.getString(DateName);
          rates.add(getCacheRate(key));
        } else {
          rates.add(Future.succeededFuture(1.0f));
        }
      }

      // Step 2: wait for all rates, then convert amounts in each record
      return Future.all(rates).map(r -> {
        for (int i = 0; i < data.size(); i++) {
          JsonObject record = data.getJsonObject(i);
          Float rate = r.resultAt(i);
          record.put("Currency", currencyTo);
          record.put("Rate", rate);

          for (String field : CURRENCY_RELATED_TARGET) {
            if (record.containsKey(field)) {
              Double value = record.getDouble(field);
              Double result = BigDecimal.valueOf(value * rate).setScale(2, RoundingMode.HALF_UP).doubleValue();
              record.put(field, result);
            }
          }
        }
        // log.debug("after convertCurrency: {}", data);
        return data;
      });

    } catch (Exception e) {
      log.error("{}", e);
      return Future.failedFuture(e.getMessage());
    }
  }

}