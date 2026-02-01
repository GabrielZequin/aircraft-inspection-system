package com.soenas.aircraft.inspection.controller;

import com.soenas.aircraft.inspection.model.Aircraft;
import com.soenas.aircraft.inspection.model.Role;
import com.soenas.aircraft.inspection.model.User;
import com.soenas.aircraft.inspection.repository.AircraftRepository;
import com.soenas.aircraft.inspection.repository.UserRepository;
import com.soenas.aircraft.inspection.service.AircraftService;
import com.soenas.aircraft.inspection.service.SummaryService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/aircraft")
public class AircraftController {

    private final SummaryService summaryService;
    private final AircraftService aircraftService;
    private final AircraftRepository repo;
    private final UserRepository userRepo;

    public AircraftController(AircraftService aircraftService,
                              SummaryService summaryService, AircraftRepository repo, UserRepository userRepo) {
        this.aircraftService = aircraftService;
        this.summaryService = summaryService;
        this.repo = repo;
        this.userRepo = userRepo;
    }

    // Listado de aircraft
    @GetMapping
    public String list(Model model, Authentication auth) {

        var u = userRepo.findByUsername(auth.getName()).orElseThrow();

        model.addAttribute("meRole", u.getRole());
        model.addAttribute("aircraftList", repo.findFleetRows());

        return "aircraft/list";
    }

    // Resumen por MSN
    @GetMapping("/{msn}")
    public String summary(@PathVariable String msn,
                          Model model,
                          Authentication auth) {

        var u = userRepo.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("meRole", u.getRole());

        var aircraft = summaryService.getAircraftOrThrow(msn);
        var rows = summaryService.buildSummaryRows(msn);
        var totals = summaryService.buildStatusTotals(msn);
        var totalRow = rows.stream()
                .filter(r -> r.getGroupNumber() == 0)
                .findFirst()
                .orElse(null);

        model.addAttribute("totalRow", totalRow);
        model.addAttribute("aircraft", aircraft);
        model.addAttribute("rows", rows);
        model.addAttribute("totals", totals);

        return "aircraft/summary";
    }

    @GetMapping("/new")
    public String newAircraftForm(Model model,
                                  @AuthenticationPrincipal org.springframework.security.core.userdetails.User me) {

        model.addAttribute("aircraft", new Aircraft());

        // Obtener Role del usuario logueado
        Role meRole = null;
        if (me != null) {
            String auth = me.getAuthorities().stream()
                    .findFirst().map(a -> a.getAuthority()).orElse(null);
            if (auth != null && auth.startsWith("ROLE_")) {
                meRole = Role.valueOf(auth.substring("ROLE_".length()));
            }
        }

        model.addAttribute("meRole", meRole);

        return "aircraft/form";
    }

    // Guardar aircraft + crear sus 13 WorkGroups
    @PostMapping
    public String saveAircraft(@ModelAttribute Aircraft aircraft){

        aircraftService.createAircraft(aircraft);

        return "redirect:/aircraft";
    }
    //Cerrar Aircraft (Solo Soenas_Admin)
    @PostMapping("/{msn}/close")
    public String closeAircraft(@PathVariable String msn,
                                Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();

        aircraftService.closeAircraft(msn, me);

        return "redirect:/aircraft/" + msn;
    }

}
