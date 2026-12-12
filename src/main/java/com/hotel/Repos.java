package com.hotel;
import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import jakarta.persistence.LockModeType;import java.time.*;import java.util.*;
interface Accounts extends JpaRepository<Account,Long>{Optional<Account> findByUsername(String u);}
interface Rooms extends JpaRepository<Room,Long>{@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Room r where r.id=:id") Optional<Room> locked(@Param("id") Long id);}
interface Bookings extends JpaRepository<Booking,Long>{List<Booking> findByCustomer(String c);@Query("select count(b) from Booking b where b.roomId=:id and b.status <> 'CANCELLED' and b.arrival < :end and b.departure > :start") long overlaps(@Param("id") Long id,@Param("start") LocalDate start,@Param("end") LocalDate end);}
