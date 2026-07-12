package statestreet.carrental.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import statestreet.carrental.config.FleetProperties;
import statestreet.carrental.entity.Reservation;
import statestreet.carrental.entity.ReservationRequest;
import statestreet.carrental.enums.CarType;
import statestreet.carrental.exceptions.CarNotAvailableException;
import statestreet.carrental.repository.InMemoryReservationRepository;
import statestreet.carrental.repository.ReservationRepository;
import statestreet.carrental.utils.FleetAvailabilityChecker;

class CarRentalServiceTest {
  private static final LocalDateTime START = LocalDateTime.of(2026, 9, 10, 14, 30);
  private CarRentalService service;

  @BeforeEach
  void setUp() {
    ReservationRepository repository = new InMemoryReservationRepository();
    FleetProperties properties = new FleetProperties();
    Map<CarType, Integer> capacity = new EnumMap<>(CarType.class);
    capacity.put(CarType.SEDAN, 3);
    capacity.put(CarType.SUV, 2);
    capacity.put(CarType.VAN, 1);
    properties.setCapacity(capacity);
    service = new CarRentalService(repository, new FleetAvailabilityChecker(properties));
  }

  @Test
  void concurrentReservations_respectFleetLimit() throws InterruptedException {
    int threads = 10;
    int capacity = 2;
    ExecutorService executor = Executors.newFixedThreadPool(threads);
    CountDownLatch startLatch = new CountDownLatch(1);
    CountDownLatch doneLatch = new CountDownLatch(threads);
    AtomicInteger successCount = new AtomicInteger(0);
    AtomicInteger failureCount = new AtomicInteger(0);

    for (int i = 0; i < threads; i++) {
      executor.submit(() -> {
        try {
          startLatch.await();
          service.reserve(new ReservationRequest(CarType.SUV, START, 2));
          successCount.incrementAndGet();
        } catch (CarNotAvailableException e) {
          failureCount.incrementAndGet();
        } catch (Exception e) {
          throw new RuntimeException(e);
        } finally {
          doneLatch.countDown();
        }
      });
    }

    startLatch.countDown();
    doneLatch.await();
    executor.shutdown();

    assertEquals(capacity, successCount.get(),
        "The number of successful bookings should be equal to the fleet limit");
    assertEquals(threads - capacity, failureCount.get(),
        "Any further attempts should result in an unavailable exception");
  }

  @Test
  void reserve_createsReservationForGivenTypeDateAndDuration() {
    ReservationRequest request = new ReservationRequest(CarType.SEDAN, START, 4);
    Reservation reservation = service.reserve(request);
    assertNotNull(reservation.id());
    assertEquals(CarType.SEDAN, reservation.carType());
    assertEquals(START, reservation.getStart());
    assertEquals(START.plusDays(4), reservation.getEnd());
  }

  @ParameterizedTest
  @EnumSource(CarType.class)
  void reserve_supportsAllCarTypes(CarType type) {
    Reservation reservation = service.reserve(new ReservationRequest(type, START, 1));
    assertEquals(type, reservation.carType());
  }

  @Test
  void reserve_respectsFleetLimitForCarType() {
    service.reserve(new ReservationRequest(CarType.VAN, START, 2));
    assertThrows(CarNotAvailableException.class,
        () -> service.reserve(new ReservationRequest(CarType.VAN, START.plusHours(1), 2)));
  }

  @Test
  void reserve_allowsNonOverlappingReservationsUpToCapacity() {
    service.reserve(new ReservationRequest(CarType.SUV, START, 1));
    service.reserve(new ReservationRequest(CarType.SUV, START.plusDays(1), 1));
    Reservation third = service.reserve(new ReservationRequest(CarType.SUV, START.plusDays(2), 1));
    assertNotNull(third.id());
  }

  @Test
  void reserve_rejectsWhenAllCarsOfTypeAreBooked() {
    service.reserve(new ReservationRequest(CarType.SUV, START, 5));
    service.reserve(new ReservationRequest(CarType.SUV, START, 5));
    assertThrows(CarNotAvailableException.class,
        () -> service.reserve(new ReservationRequest(CarType.SUV, START.plusDays(1), 1)));
  }

  @Test
  void getAvailableCount_reflectsExistingReservations() {
    service.reserve(new ReservationRequest(CarType.SEDAN, START, 3));
    assertEquals(2, service.getAvailableCount(CarType.SEDAN, START, 2));
  }

  @Test
  void reserve_rejectsInvalidDuration() {
    assertThrows(IllegalArgumentException.class,
        () -> new ReservationRequest(CarType.SEDAN, START, 0));
  }
}