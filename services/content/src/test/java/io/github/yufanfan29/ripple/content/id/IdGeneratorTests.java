package io.github.yufanfan29.ripple.content.id;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class IdGeneratorTests {

  private static final Instant ONE_SECOND_AFTER_EPOCH = IdGenerator.EPOCH.plusMillis(1_000);

  @Test
  void idHoldsTimestampWorkerIdAndSequence() {
    IdGenerator generator = new IdGenerator(5, new SettableClock(ONE_SECOND_AFTER_EPOCH));

    long id = generator.nextId();

    assertThat(timestampOf(id)).isEqualTo(1_000);
    assertThat(workerIdOf(id)).isEqualTo(5);
    assertThat(sequenceOf(id)).isZero();
  }

  @Test
  void idsInTheSameMillisecondCountUp() {
    IdGenerator generator = new IdGenerator(5, new SettableClock(ONE_SECOND_AFTER_EPOCH));

    long first = generator.nextId();
    long second = generator.nextId();

    assertThat(timestampOf(second)).isEqualTo(timestampOf(first));
    assertThat(sequenceOf(second)).isEqualTo(1);
    assertThat(second).isGreaterThan(first);
  }

  @Test
  void idsGrowWithTime() {
    SettableClock clock = new SettableClock(ONE_SECOND_AFTER_EPOCH);
    IdGenerator generator = new IdGenerator(5, clock);
    generator.nextId();
    long last = generator.nextId();

    clock.set(ONE_SECOND_AFTER_EPOCH.plusMillis(1));
    long next = generator.nextId();

    assertThat(sequenceOf(next)).isZero();
    assertThat(next).isGreaterThan(last);
  }

  @Test
  void waitsForTheNextMillisecondWhenTheSequenceRunsOut() {
    // nextId reads the clock once per call, and again while it waits. The clock stays at
    // the same millisecond for 4,096 IDs plus one more read, then moves on.
    InstantSource clock = new ClockThatMovesAfter(4_097, ONE_SECOND_AFTER_EPOCH);
    IdGenerator generator = new IdGenerator(5, clock);
    for (int i = 0; i < 4_096; i++) {
      generator.nextId();
    }

    long id = generator.nextId();

    assertThat(timestampOf(id)).isEqualTo(1_001);
    assertThat(sequenceOf(id)).isZero();
  }

  @Test
  void failsWhenTheClockMovesBackwards() {
    SettableClock clock = new SettableClock(ONE_SECOND_AFTER_EPOCH);
    IdGenerator generator = new IdGenerator(5, clock);
    generator.nextId();

    clock.set(ONE_SECOND_AFTER_EPOCH.minusMillis(1));

    assertThatIllegalStateException()
        .isThrownBy(generator::nextId)
        .withMessageContaining("backwards");
  }

  @Test
  void rejectsTimesBeforeTheEpoch() {
    IdGenerator generator = new IdGenerator(5, new SettableClock(IdGenerator.EPOCH.minusMillis(1)));

    assertThatIllegalStateException().isThrownBy(generator::nextId);
  }

  @Test
  void rejectsTimesThatNeedMoreThan41Bits() {
    Instant tooLate = IdGenerator.EPOCH.plusMillis(1L << 41);
    IdGenerator generator = new IdGenerator(5, new SettableClock(tooLate));

    assertThatIllegalStateException().isThrownBy(generator::nextId);
  }

  @Test
  void acceptsWorkerIdsThatFitInTenBits() {
    InstantSource clock = new SettableClock(ONE_SECOND_AFTER_EPOCH);

    assertThat(workerIdOf(new IdGenerator(0, clock).nextId())).isZero();
    assertThat(workerIdOf(new IdGenerator(1_023, clock).nextId())).isEqualTo(1_023);
  }

  @Test
  void rejectsWorkerIdsThatDoNotFitInTenBits() {
    InstantSource clock = new SettableClock(ONE_SECOND_AFTER_EPOCH);

    assertThatIllegalArgumentException().isThrownBy(() -> new IdGenerator(-1, clock));
    assertThatIllegalArgumentException().isThrownBy(() -> new IdGenerator(1_024, clock));
  }

  @Test
  void idsAreUniqueAcrossThreads() throws Exception {
    IdGenerator generator = new IdGenerator(5, InstantSource.system());
    int threads = 8;
    int idsPerThread = 20_000;
    Callable<List<Long>> task =
        () -> {
          List<Long> ids = new ArrayList<>(idsPerThread);
          for (int i = 0; i < idsPerThread; i++) {
            ids.add(generator.nextId());
          }
          return ids;
        };

    Set<Long> all = new HashSet<>();
    ExecutorService executor = Executors.newFixedThreadPool(threads);
    try {
      for (Future<List<Long>> result : executor.invokeAll(Collections.nCopies(threads, task))) {
        all.addAll(result.get());
      }
    } finally {
      executor.shutdownNow();
    }

    assertThat(all).hasSize(threads * idsPerThread);
  }

  private static long timestampOf(long id) {
    return id >>> 22;
  }

  private static long workerIdOf(long id) {
    return (id >>> 12) & 1_023;
  }

  private static long sequenceOf(long id) {
    return id & 4_095;
  }

  /** A clock that a test sets by hand. */
  private static final class SettableClock implements InstantSource {

    private Instant now;

    SettableClock(Instant now) {
      this.now = now;
    }

    void set(Instant now) {
      this.now = now;
    }

    @Override
    public Instant instant() {
      return now;
    }
  }

  /** A clock that shows one instant for a number of reads, then a millisecond later. */
  private static final class ClockThatMovesAfter implements InstantSource {

    private final int reads;
    private final Instant start;
    private int count;

    ClockThatMovesAfter(int reads, Instant start) {
      this.reads = reads;
      this.start = start;
    }

    @Override
    public Instant instant() {
      count++;
      return count <= reads ? start : start.plusMillis(1);
    }
  }
}
