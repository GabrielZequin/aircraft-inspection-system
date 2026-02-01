package com.soenas.aircraft.inspection.controller;

import com.soenas.aircraft.inspection.model.*;
import com.soenas.aircraft.inspection.repository.UserRepository;
import com.soenas.aircraft.inspection.repository.WorkGroupRepository;
import com.soenas.aircraft.inspection.service.OilService;
import com.soenas.aircraft.inspection.service.SummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class OilController {

    private final OilService oilService;
    private final UserRepository userRepo;
    private final SummaryService summaryService;
    private final WorkGroupRepository wgRepo;

    public OilController(OilService oilService,
                         UserRepository userRepo,
                         SummaryService summaryService,
                         WorkGroupRepository wgRepo) {
        this.oilService = oilService;
        this.userRepo = userRepo;
        this.summaryService = summaryService;
        this.wgRepo = wgRepo;
    }
    //VER OIL
    @GetMapping("/aircraft/{msn}/groups/{groupNumber}/oil/{sequence}")
    public String viewOil(@PathVariable String msn,
                          @PathVariable int groupNumber,
                          @PathVariable int sequence,
                          @RequestParam(required = false) OilItemStatus status,
                          @RequestParam(required = false) String q,
                          Authentication auth,
                          Model model) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();

        var aircraft = summaryService.getAircraftOrThrow(msn);

        // group (la vista lo usa)
        var group = wgRepo.findByAircraft_MsnAndNumber(msn, groupNumber)
                .orElseThrow(() -> new RuntimeException("WorkGroup not found: " + groupNumber));

        // oil + items
        Oil oil = oilService.getOilOrThrow(msn, groupNumber, sequence);
        var items = oilService.getItems(oil, status, q);

        // oils list para el selector
        var oils = oilService.listOils(msn, groupNumber);

        // counts para la tabla de estados + chart
        var statusCounts = summaryService.buildCountsForGroup(msn, groupNumber);

        model.addAttribute("msn", msn);
        model.addAttribute("groupNumber", groupNumber);
        model.addAttribute("sequence", sequence);

        model.addAttribute("aircraft", aircraft);
        model.addAttribute("group", group);
        model.addAttribute("oils", oils);

        model.addAttribute("oil", oil);
        model.addAttribute("items", items);

        model.addAttribute("statusCounts", statusCounts);

        model.addAttribute("meRole", me.getRole());
        model.addAttribute("status", status);
        model.addAttribute("q", q);

        model.addAttribute("allStatuses", OilItemStatus.values());

        return "groups/detail";
    }

    //CAMBIAR ESTADO DE OIL
    @PostMapping("/oil/{oilId}/status")
    public String updateStatus(@PathVariable Long oilId,
                               @RequestParam OilItemStatus status,
                               @RequestParam String msn,
                               @RequestParam int groupNumber,
                               @RequestParam int sequence,
                               Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        oilService.updateItemStatus(oilId, status, me);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + sequence;
    }

    @PostMapping("/oil/item/{itemId}/draft")
    public String saveDraft(@PathVariable Long itemId,
                            @RequestParam String fieldName,
                            @RequestParam String value,
                            @RequestParam String msn,
                            @RequestParam int groupNumber,
                            @RequestParam int sequence,
                            Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        oilService.saveFieldDraft(itemId, fieldName, value, me);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + sequence + "#item-" + itemId;
    }

    @PostMapping("/oil/item/{itemId}/send")
    public String send(@PathVariable Long itemId,
                       @RequestParam String fieldName,
                       @RequestParam String value,
                       @RequestParam String msn,
                       @RequestParam int groupNumber,
                       @RequestParam int sequence,
                       Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        oilService.sendField(itemId, fieldName, value, me);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + sequence + "#item-" + itemId;
    }

    // Cambia el status del ITEM (OilItemStatus)
    @PostMapping("/oil/item/{itemId}/status")
    public String updateItemStatus(@PathVariable Long itemId,
                                   @RequestParam OilItemStatus status,
                                   @RequestParam String msn,
                                   @RequestParam int groupNumber,
                                   @RequestParam int sequence,
                                   Authentication auth) {

        User me = userRepo.findByUsername(auth.getName()).orElseThrow();
        oilService.updateItemStatus(itemId, status, me);

        return "redirect:/aircraft/" + msn + "/groups/" + groupNumber + "/oil/" + sequence + "#item-" + itemId;
    }

    @GetMapping("/oil/item/{itemId}/history")
    @ResponseBody
    public ResponseEntity<?> itemHistory(@PathVariable Long itemId) {

        var history = oilService.getItemHistory(itemId);

        var dto = history.stream().map(h -> Map.of(
                "createdAt", String.valueOf(h.getCreatedAt()),
                "author", h.getAuthor() != null ? h.getAuthor().getUsername() : "-",
                "fieldName", h.getFieldName(),
                "messageStatus", h.getMessageStatus().name(),
                "oldValue", h.getOldValue() != null ? h.getOldValue() : "",
                "newValue", h.getNewValue() != null ? h.getNewValue() : ""
        )).collect(Collectors.toList());

        return ResponseEntity.ok(dto);
    }
}
