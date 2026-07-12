package statestreet.carrental.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public record ReservationPeriod(LocalDateTime start, LocalDateTime end) {
  public ReservationPeriod {
    Objects.requireNonNull(start, "start");
    Objects.requireNonNull(end, "end");
    if (!end.isAfter(start)) {
      throw new IllegalArgumentException("end must be after start");
    }
  }

  public static ReservationPeriod ofDays(LocalDateTime start, int numberOfDays) {
    if (numberOfDays <= 0) {
      throw new IllegalArgumentException("numberOfDays must be positive");
    }
    return new ReservationPeriod(start, start.plusDays(numberOfDays));
  }

  public boolean overlaps(ReservationPeriod other) {
    return start.isBefore(other.end) && other.start.isBefore(end);
  }
}
