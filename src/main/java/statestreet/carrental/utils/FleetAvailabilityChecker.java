package statestreet.carrental.utils;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import statestreet.carrental.config.FleetProperties;
import statestreet.carrental.entity.Reservation;
import statestreet.carrental.entity.ReservationPeriod;
import statestreet.carrental.enums.CarType;
import statestreet.carrental.exceptions.CarNotAvailableException;

@Component
@AllArgsConstructor
public class FleetAvailabilityChecker {

  private final FleetProperties fleetProperties;

  public void ensureAvailable(CarType carType, ReservationPeriod requestedPeriod, List<Reservation> existing) {
    long overlapping = existing.stream()
        .filter(r -> r.carType() == carType)
        .filter(r -> r.period().overlaps(requestedPeriod))
        .count();
    int capacity = fleetProperties.getCapacityFor(carType);
    if (overlapping >= capacity) {
      throw new CarNotAvailableException(
          carType,
          "all %d %s(s) are already reserved for the requested period".formatted(capacity, carType)
      );
    }
  }

  public int availableCount(CarType carType, ReservationPeriod period, List<Reservation> existing) {
    long overlapping = existing.stream()
        .filter(r -> r.carType() == carType)
        .filter(r -> r.period().overlaps(period))
        .count();
    return fleetProperties.getCapacityFor(carType) - (int) overlapping;
  }
}