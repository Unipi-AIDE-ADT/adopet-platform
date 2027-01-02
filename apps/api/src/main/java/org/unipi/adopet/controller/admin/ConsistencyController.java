package org.unipi.adopet.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.unipi.adopet.dto.response.ReconciliationReport;
import org.unipi.adopet.sync.ReconciliationService;
import org.unipi.adopet.util.ApiPaths;

@RestController
@RequestMapping(ApiPaths.ADMIN + "/consistency")
@RequiredArgsConstructor
public class ConsistencyController {

    private final ReconciliationService reconciliationService;

    @GetMapping
    public ReconciliationReport check() {
        return reconciliationService.check();
    }

    @PostMapping("/repair")
    public ReconciliationReport repair() {
        return reconciliationService.repair();
    }
}
