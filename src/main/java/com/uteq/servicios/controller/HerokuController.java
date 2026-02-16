package com.uteq.servicios.controller;

import com.uteq.servicios.service.HerokuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/heroku")
public class HerokuController {

    private final HerokuService herokuService;

    public HerokuController(HerokuService herokuService) {
        this.herokuService = herokuService;
    }

    @GetMapping("/account")
    public Object account() {
        return herokuService.getAccount();
    }

    @GetMapping("/apps")
    public Object apps() {
        return herokuService.listApps();
    }

    @GetMapping("/regions")
    public Object regions() {
        return herokuService.listRegions();
    }

    @GetMapping("/dyno-sizes")
    public Object dynoSizes() {
        return herokuService.listDynoSizes();
    }

    @GetMapping("/deployment-summary")
    public Map<String, Object> deploymentSummary() {
        return herokuService.deploymentSummary();
    }
}
