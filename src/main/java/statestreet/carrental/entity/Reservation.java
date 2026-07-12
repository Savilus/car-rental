package statestreet.carrental.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import statestreet.carrental.enums.CarType;

public record Reservation(UUID id, CarType carType, ReservationPeriod period) {
  public Reservation(CarType carType, ReservationPeriod period) {
    this(UUID.randomUUID(), carType, period);
  }

  public Reservation(UUID id, CarType carType, ReservationPeriod period) {
    this.id = Objects.requireNonNull(id, "id");
    this.carType = Objects.requireNonNull(carType, "carType");
    this.period = Objects.requireNonNull(period, "period");
  }

  public LocalDateTime getStart() {
    return period.start();
  }

  public LocalDateTime getEnd() {
    return period.end();
  }

}