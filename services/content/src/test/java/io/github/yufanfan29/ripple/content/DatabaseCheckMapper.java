package io.github.yufanfan29.ripple.content;

import java.time.Instant;
import org.apache.ibatis.annotations.Mapper;

/** Queries that check how the content service talks to MySQL. Only tests use it. */
@Mapper
interface DatabaseCheckMapper {

  boolean tableExists(String tableName);

  String sessionTimeZone();

  /** Sends an instant to MySQL and returns the DATETIME(6) that MySQL received, as text. */
  String formatAsDatetime(Instant instant);

  /** Sends DATETIME(6) text to MySQL and reads the result back as an instant. */
  Instant parseDatetime(String datetime);
}
