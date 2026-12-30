package com.smartbudget.controller;

import com.smartbudget.dto.DashboardData;
import com.smartbudget.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.Month;
import java.util.stream.IntStream;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        int selectedYear = (year == null || year < 2000 || year > 2100) ? now.getYear() : year;
        int selectedMonth = (month == null || month < 1 || month > 12) ? now.getMonthValue() : month;

        DashboardData data = dashboardService.getDashboardData(selectedYear, selectedMonth);

        model.addAttribute("dashboard", data);
        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }
}
