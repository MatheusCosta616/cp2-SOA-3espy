package com.example.sishotel.repository;

import com.example.sishotel.model.Reservation;
import com.example.sishotel.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    List<Reservation> findByGuestId(String guestId);

    List<Reservation> findByRoomId(String roomId);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findByRoomIdAndStatusNot(String roomId, ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.roomId = :roomId " +
            "AND r.status IN ('CREATED', 'CHECKED_IN') " +
            "AND r.checkinExpected < :checkout " +
            "AND r.checkoutExpected > :checkin")
    List<Reservation> findOverlappingReservations(
            @Param("roomId") String roomId,
            @Param("checkin") LocalDate checkin,
            @Param("checkout") LocalDate checkout
    );
}