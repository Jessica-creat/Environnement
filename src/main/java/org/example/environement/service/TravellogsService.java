package org.example.environement.service;

import org.example.environement.dto.travellogs.TravellogDtoReceive;
import org.example.environement.dto.travellogs.TravellogDtoResponse;
import org.example.environement.dto.travellogs.TravellogDtoStat;
import org.example.environement.entity.Observation;
import org.example.environement.entity.Travellog;
import org.example.environement.exception.NotFoundException;
import org.example.environement.repository.ObservationRepository;
import org.example.environement.repository.TravellogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TravellogsService {

    private final TravellogRepository travellogRepository;
    private final ObservationRepository observationRepository;

    public TravellogsService(TravellogRepository travellogRepository,
                             ObservationRepository observationRepository) {
        this.travellogRepository = travellogRepository;
        this.observationRepository = observationRepository;
    }

    public List<TravellogDtoResponse> get(int limit) {
        return travellogRepository.findAll(PageRequest.of(0, limit))
                .stream()
                .map(Travellog::entityToDto)
                .collect(Collectors.toList());
    }

    public TravellogDtoStat getStat(long observationId) {
        List<Travellog> logs = travellogRepository.findTravellogByObservation_Id(observationId);
        TravellogDtoStat stat = new TravellogDtoStat();

        logs.forEach(log -> {
            stat.addTotalDistanceKm(log.getDistanceKm());
            stat.addTotalEmissionsKg(log.getEstimatedCo2Kg());
            stat.addMode(log.getMode().toString(), log.getDistanceKm());
        });

        return stat;
    }

    public TravellogDtoResponse create(TravellogDtoReceive travellogDtoReceive, long observationId) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found with id: " + observationId));

        Travellog travellog = travellogDtoReceive.dtoToEntity();
        travellog.setObservation(observation);
        travellog.calculateCO2();

        Travellog savedTravellog = travellogRepository.save(travellog);
        return savedTravellog.entityToDto();
    }

    public Map<String, TravellogDtoStat> getStatForUserLastMonth(String username) {
        LocalDate oneMonthAgo = LocalDate.now().minusMonths(1);
        List<Travellog> logs = travellogRepository.findTravellogByObservation_ObserverNameAndObservation_ObservationDateAfter(
                username, oneMonthAgo);

        Map<String, TravellogDtoStat> stats = new HashMap<>();
        TravellogDtoStat stat = new TravellogDtoStat();

        logs.forEach(log -> {
            stat.addTotalDistanceKm(log.getDistanceKm());
            stat.addTotalEmissionsKg(log.getEstimatedCo2Kg());
            stat.addMode(log.getMode().toString(), log.getDistanceKm());
        });

        stats.put(username, stat);
        return stats;
    }
}