package io.github.yufanfan29.ripple.content.id;

import java.time.Instant;
import java.time.InstantSource;

/**
 * Creates 64-bit IDs that are unique and ordered by creation time, in the style of Twitter's
 * Snowflake.
 *
 * <p>An ID has four parts, from the highest bit to the lowest:
 *
 * <pre>
 *  0 | timestamp (41 bits) | worker ID (10 bits) | sequence (12 bits)
 * </pre>
 *
 * <ul>
 *   <li>The top bit is always 0, so every ID is a positive {@code long}.
 *   <li>The timestamp counts milliseconds since {@link #EPOCH}. 41 bits last about 69 years.
 *   <li>The worker ID tells running instances apart, so two instances never create the same ID.
 *   <li>The sequence counts the IDs created in one millisecond, up to 4,096.
 * </ul>
 *
 * <p>One generator is safe to use from many threads.
 */
public final class IdGenerator {

  /** The instant that ID timestamps count from. */
  public static final Instant EPOCH = Instant.parse("2026-01-01T00:00:00Z");

  private static final int WORKER_ID_BITS = 10;
  private static final int SEQUENCE_BITS = 12;
  private static final long MAX_TIMESTAMP = (1L << 41) - 1;
  private static final long MAX_WORKER_ID = (1L << WORKER_ID_BITS) - 1;
  private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;

  private final long workerId;
  private final InstantSource clock;

  // nextId is synchronized, so only one thread at a time reads or changes these two fields.
  private long lastTimestamp = -1;
  private long sequence;

  /**
   * Creates a generator.
   *
   * @param workerId 0 to 1023. Every running instance needs its own worker ID.
   * @param clock where the time comes from. Tests pass a clock they control.
   */
  public IdGenerator(long workerId, InstantSource clock) {
    if (workerId < 0 || workerId > MAX_WORKER_ID) {
      throw new IllegalArgumentException(
          "worker ID must be between 0 and " + MAX_WORKER_ID + ", but was " + workerId);
    }
    this.workerId = workerId;
    this.clock = clock;
  }

  /**
   * Returns a new ID.
   *
   * @throws IllegalStateException if the clock moved backwards, or shows a time that the 41-bit
   *     timestamp cannot hold
   */
  public synchronized long nextId() {
    long timestamp = currentTimestamp();
    if (timestamp == lastTimestamp) {
      sequence = (sequence + 1) & MAX_SEQUENCE;
      if (sequence == 0) {
        // This millisecond already has 4,096 IDs, so wait for the next one.
        timestamp = waitForNextMillisecond();
      }
    } else {
      sequence = 0;
    }
    lastTimestamp = timestamp;
    return (timestamp << (WORKER_ID_BITS + SEQUENCE_BITS)) | (workerId << SEQUENCE_BITS) | sequence;
  }

  private long waitForNextMillisecond() {
    long timestamp;
    do {
      Thread.onSpinWait();
      timestamp = currentTimestamp();
    } while (timestamp == lastTimestamp);
    return timestamp;
  }

  /**
   * Returns the milliseconds since {@link #EPOCH}. It fails instead of returning an earlier time
   * than before, because an earlier time could repeat an ID that was already handed out.
   */
  private long currentTimestamp() {
    long millis = clock.millis();
    long timestamp = millis - EPOCH.toEpochMilli();
    if (timestamp < 0 || timestamp > MAX_TIMESTAMP) {
      throw new IllegalStateException(
          "the clock shows " + Instant.ofEpochMilli(millis) + ", which IDs cannot hold");
    }
    if (timestamp < lastTimestamp) {
      throw new IllegalStateException(
          "the clock moved backwards by " + (lastTimestamp - timestamp) + " ms");
    }
    return timestamp;
  }
}
