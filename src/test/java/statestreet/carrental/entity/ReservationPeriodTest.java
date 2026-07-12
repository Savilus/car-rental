package statestreet.carrental.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ReservationPeriodTest {
  private static final LocalDateTime BASE = LocalDateTime.of(2026, 7, 15, 10, 0);

  @Test
  void ofDays_createsPeriodWithCorrectEnd() {
    ReservationPeriod period = ReservationPeriod.ofDays(BASE, 3);
    assertTrue(period.start().isEqual(BASE));
    assertTrue(period.end().isEqual(BASE.plusDays(3)));
  }

  @Test
  void ofDays_rejectsNonPositiveDuration() {
    assertThrows(IllegalArgumentException.class, () -> ReservationPeriod.ofDays(BASE, 0));
    assertThrows(IllegalArgumentException.class, () -> ReservationPeriod.ofDays(BASE, -1));
  }

  @Test
  void overlaps_whenPeriodsIntersect() {
    ReservationPeriod a = ReservationPeriod.ofDays(BASE, 2);
    ReservationPeriod b = ReservationPeriod.ofDays(BASE.plusDays(1), 2);
    assertTrue(a.overlaps(b));
    assertTrue(b.overlaps(a));
  }

  @Test
  void overlaps_falseWhenPeriodsAreAdjacent() {
    ReservationPeriod a = ReservationPeriod.ofDays(BASE, 2);
    ReservationPeriod b = ReservationPeriod.ofDays(BASE.plusDays(2), 1);
    assertFalse(a.overlaps(b));
  }

  @Test
  void overlaps_falseWhenPeriodsAreDisjoint() {
    ReservationPeriod a = ReservationPeriod.ofDays(BASE, 1);
    ReservationPeriod b = ReservationPeriod.ofDays(BASE.plusDays(5), 1);
    assertFalse(a.overlaps(b));
  }

  @Test
  void constructor_rejectsEndBeforeOrEqualStart() {
    assertThrows(IllegalArgumentException.class,
        () -> new ReservationPeriod(BASE, BASE));
    assertThrows(IllegalArgumentException.class,
        () -> new ReservationPeriod(BASE, BASE.minusHours(1)));
  }

  @Test
  void ofDays_acceptsValidInput() {
    assertDoesNotThrow(() -> ReservationPeriod.ofDays(BASE, 1));
  }
}
