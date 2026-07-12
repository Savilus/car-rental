package statestreet.carrental.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import statestreet.carrental.entity.Reservation;
import statestreet.carrental.entity.ReservationPeriod;
import statestreet.carrental.entity.ReservationRequest;
import statestreet.carrental.enums.CarType;
import statestreet.carrental.repository.ReservationRepository;
import statestreet.carrental.utils.FleetAvailabilityChecker;

@Service
@AllArgsConstructor
public class CarRentalService {

  private final ReservationRepository reservationRepository;
  private final FleetAvailabilityChecker availabilityChecker;

  public Reservation reserve(ReservationRequest request) {
    Objects.requireNonNull(request, "request");
    Objects.requireNonNull(request.startDateTime(), "startDateTime");
    Objects.requireNonNull(request.carType(), "carType");

    synchronized (request.carType()) {
      ReservationPeriod period = ReservationPeriod.ofDays(request.startDateTime(), request.numberOfDays());
      List<Reservation> existing = reservationRepository.findByCarType(request.carType());
      availabilityChecker.ensureAvailable(request.carType(), period, existing);
      Reservation reservation = new Reservation(request.carType(), period);
      return reservationRepository.save(reservation);
    }
  }

  public int getAvailableCount(CarType carType, LocalDateTime start, int numberOfDays) {
    ReservationPeriod period = ReservationPeriod.ofDays(start, numberOfDays);
    return availabilityChecker.availableCount(
        carType,
        period,
        reservationRepository.findByCarType(carType)
    );
  }
}