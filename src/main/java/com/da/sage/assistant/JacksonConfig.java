/***********************************************************************************************************************
 * @Author                : Robert Huang<56649783@qq.com>                                                              *
 * @CreatedDate           : 2026-02-04 14:39:45                                                                        *
 * @LastEditors           : Robert Huang<56649783@qq.com>                                                              *
 * @LastEditDate          : 2026-12-20 04:32:13                                                                        *
 * @CopyRight             : Dedienne Aerospace China ZhuHai                                                            *
 **********************************************************************************************************************/
package com.da.sage.assistant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

import org.kinotic.vertx.jackson3.VertxJackson3Codec;

import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

public final class JacksonConfig {

  /** "yyyy-MM-dd" — LocalDateTime 也输出这个（只取日期部分） */
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

  public static void setup() {
    // vertx-jackson3-codec 提供干净的扩展点：基于 VertxJackson3Codec.mapper()
    // 重建配置好的 ObjectMapper，再用 setMapper(...) 替换，无需反射/Unsafe。
    SimpleModule timeModule = new SimpleModule("TimeModule");
    timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_FORMATTER));
    timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DATE_FORMATTER));
    timeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(TIME_FORMATTER));

    ObjectMapper configured = VertxJackson3Codec.mapper().rebuild()
        .defaultTimeZone(TimeZone.getTimeZone("UTC"))
        .addModule(timeModule)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
        .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
        .build();

    VertxJackson3Codec.setMapper(configured);
  }
}