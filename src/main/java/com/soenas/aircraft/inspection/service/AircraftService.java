package com.soenas.aircraft.inspection.service;

import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.User;
import com.soenas.aircraft.inspection.repository.AircraftRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AircraftService {

    private final AircraftRepository aircraftRepo;
    private final WorkGroupService workGroupService;

    public AircraftService(AircraftRepository aircraftRepo,
                           WorkGroupService workGroupService) {
        this.aircraftRepo = aircraftRepo;
        this.workGroupService = workGroupService;
    }

    public Aircraft createAircraft(Aircraft aircraft) {

        // guardar aircraft primero
        Aircraft saved = aircraftRepo.save(aircraft);

        // crear sus 13 workgroups
        workGroupService.createDefaultGroups(saved);

        return saved;
    }
    public List<Aircraft> findAll() {
        return aircraftRepo.findAll();
    }

    @Transactional
    public void closeAircraft(String msn, User actor) {

        Aircraft ac = aircraftRepo.findByMsn(msn).orElseThrow();

        if (ac.isClosed()) return; // ya cerrado

        ac.setClosed(true);
        ac.setClosedAt(LocalDateTime.now());
        ac.setClosedBy(actor);

        aircraftRepo.save(ac);
    }


}

