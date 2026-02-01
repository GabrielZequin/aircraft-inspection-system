package com.soenas.aircraft.inspection.controller;

import com.soenas.aircraft.inspection.model.User;
import com.soenas.aircraft.inspection.repository.UserRepository;
import com.soenas.aircraft.inspection.repository.WorkGroupRepository;
import com.soenas.aircraft.inspection.service.OilService;
import com.soenas.aircraft.inspection.service.SummaryService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WorkGroupController {

    private final OilService oilService;
    private final UserRepository userRepo;
    private final WorkGroupRepository wgRepo;
    private final SummaryService summaryService;

    public WorkGroupController(OilService oilService,
                               UserRepository userRepo,
                               WorkGroupRepository wgRepo,
                               SummaryService summaryService) {
        this.oilService = oilService;
        this.userRepo = userRepo;
        this.wgRepo = wgRepo;
        this.summaryService = summaryService;
    }

    @GetMapping("/aircraft/{msn}/groups/{groupNumber}")
    public String groupDetail(@PathVariable String msn,
                              @PathVariable int groupNumber) {

        var oils = oilService.listOils(msn, groupNumber);

        if (oils.isEmpty()) {
            // si no hay OILs, mandalo a crear uno
            return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/new?initialItems=10";
        }

        int lastSeq = oils.get(0).getSequence(); // ideal: lista ordenada desc
        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + lastSeq;
    }
    @GetMapping("/aircraft/{msn}/groups/{groupNumber}/oil/new")
    public String newOilGet(@PathVariable String msn,
                            @PathVariable int groupNumber,
                            @RequestParam(defaultValue = "10") int initialItems,
                            Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        var oil = oilService.createNewOil(msn, groupNumber, me, initialItems);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + oil.getSequence();
    }

    @PostMapping("/aircraft/{msn}/groups/{groupNumber}/oil/new")
    public String newOil(@PathVariable String msn,
                         @PathVariable int groupNumber,
                         @RequestParam(defaultValue = "10") int initialItems,
                         Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        var oil = oilService.createNewOil(msn, groupNumber, me, initialItems);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + oil.getSequence();
    }
}
