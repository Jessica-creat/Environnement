package org.example.environement.repository;

import org.example.environement.entity.Travellog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TravellogRepository extends JpaRepository<Travellog, Long> {
    List<Travellog> findTravellogByObservation_Id(long id);

    List<Travellog> findTravellogByObservation_ObserverNameAndObservation_ObservationDateAfter(
            String observerName, LocalDate date);
}
