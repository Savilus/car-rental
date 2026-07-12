package statestreet.carrental.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import statestreet.carrental.config.FleetProperties;
import statestreet.carrental.entity.Reservation;
import statestreet.carrental.entity.ReservationPeriod;
import statestreet.carrental.enums.CarType;
import statestreet.carrental.exceptions.CarNotAvailableException;

class FleetAvailabilityCheckerTest {
  private static final LocalDateTime START = LocalDateTime.of(2026, 8, 1, 9, 0);
  private FleetAvailabilityChecker checker;

  @BeforeEach
  void setUp() {
    FleetProperties properties = new FleetProperties();
    Map<CarType, Integer> capacity = new EnumMap<>(CarType.class);
    capacity.put(CarType.SEDAN, 2);
    capacity.put(CarType.SUV, 1);
    capacity.put(CarType.VAN, 1);
    properties.setCapacity(capacity);
    checker = new FleetAvailabilityChecker(properties);
  }

  @Test
  void ensureAvailable_allowsWhenBelowCapacity() {
    ReservationPeriod requested = ReservationPeriod.ofDays(START, 2);
    List<Reservation> existing = List.of(
        new Reservation(CarType.SEDAN, ReservationPeriod.ofDays(START, 1))
    );
    assertDoesNotThrow(() -> checker.ensureAvailable(CarType.SEDAN, requested, existing));
  }

  @Test
  void ensureAvailable_rejectsWhenCapacityExceeded() {
    ReservationPeriod requested = ReservationPeriod.ofDays(START, 3);
    List<Reservation> existing = List.of(
        new Reservation(CarType.SEDAN, ReservationPeriod.ofDays(START, 2)),
        new Reservation(CarType.SEDAN, ReservationPeriod.ofDays(START.plusHours(6), 2))
    );
    assertThrows(CarNotAvailableException.class,
        () -> checker.ensureAvailable(CarType.SEDAN, requested, existing));
  }

  @Test
  void ensureAvailable_ignoresReservationsOfOtherTypes() {
    ReservationPeriod requested = ReservationPeriod.ofDays(START, 1);
    List<Reservation> existing = List.of(
        new Reservation(CarType.SUV, ReservationPeriod.ofDays(START, 5)),
        new Reservation(CarType.VAN, ReservationPeriod.ofDays(START, 5))
    );
    assertDoesNotThrow(() -> checker.ensureAvailable(CarType.SEDAN, requested, existing));
  }

  @Test
  void availableCount_returnsRemainingSlots() {
    ReservationPeriod requested = ReservationPeriod.ofDays(START, 2);
    List<Reservation> existing = List.of(
        new Reservation(CarType.SEDAN, ReservationPeriod.ofDays(START, 1))
    );
    assertEquals(1, checker.availableCount(CarType.SEDAN, requested, existing));
  }

  @Test
  void ensureAvailable_allowsAdjacentNonOverlappingReservation() {
    ReservationPeriod requested = ReservationPeriod.ofDays(START.plusDays(2), 1);
    List<Reservation> existing = List.of(
        new Reservation(CarType.SUV, ReservationPeriod.ofDays(START, 2))
    );
    assertDoesNotThrow(() -> checker.ensureAvailable(CarType.SUV, requested, existing));
  }
}