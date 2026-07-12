package statestreet.carrental.repository;


import java.util.List;

import statestreet.carrental.entity.Reservation;
import statestreet.carrental.enums.CarType;

public interface ReservationRepository {

  Reservation save(Reservation reservation);

  List<Reservation> findByCarType(CarType carType);
}
