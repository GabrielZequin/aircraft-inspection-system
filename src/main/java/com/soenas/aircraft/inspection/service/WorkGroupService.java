package com.soenas.aircraft.inspection.service;

import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.WorkGroup;
import com.soenas.aircraft.inspection.repository.WorkGroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkGroupService {

    private final WorkGroupRepository wgRepo;

    public WorkGroupService(WorkGroupRepository wgRepo) {
        this.wgRepo = wgRepo;
    }

    public void createDefaultGroups(Aircraft aircraft) {

        List<TemplateWG> template = List.of(
                new TemplateWG(1, "Physical"),
                new TemplateWG(2, "Aircraft AD’s"),
                new TemplateWG(3, "Aircraft SB’s MOD’s"),
                new TemplateWG(4, "OCCM Components"),
                new TemplateWG(5, "HT Components"),
                new TemplateWG(6, "General Documentation"),
                new TemplateWG(7, "MPD"),
                new TemplateWG(8, "DFP"),
                new TemplateWG(9, "Eng #1"),
                new TemplateWG(10, "Eng #2"),
                new TemplateWG(11, "APU"),
                new TemplateWG(12, "Landing Gear"),
                new TemplateWG(13, "Structures / Dent And Buckle")
        );

        for (TemplateWG t : template) {

            // evita duplicados si ya existen
            boolean exists = wgRepo.existsByAircraft_IdAndNumber(aircraft.getId(), t.number());
            if (exists) continue;

            WorkGroup g = new WorkGroup(t.number(), t.name(), aircraft);
            wgRepo.save(g);
        }
    }

    private record TemplateWG(int number, String name) {}
}

