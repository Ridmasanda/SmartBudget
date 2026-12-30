package com.smartbudget.controller;

import com.smartbudget.dto.CategorySummary;
import com.smartbudget.dto.MonthlySummary;
import com.smartbudget.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String reports(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        int selectedYear = (year == null || year < 2000 || year > 2100) ? now.getYear() : year;
        int selectedMonth = (month == null || month < 1 || month > 12) ? now.getMonthValue() : month;

        YearMonth currentYm = YearMonth.of(selectedYear, selectedMonth);
        YearMonth previousYm = currentYm.minusMonths(1);

        List<MonthlySummary> yearlySummaries = reportService.getYearlySummary(selectedYear);
        MonthlySummary currentMonthSummary = reportService.getMonthlyComparison(selectedYear, selectedMonth);
        MonthlySummary previousMonthSummary = reportService.getMonthlyComparison(
                previousYm.getYear(), previousYm.getMonthValue());
        List<CategorySummary> categorySummaries = reportService.getCategoryAnalysis(selectedYear, selectedMonth);

        BigDecimal yearTotalIncome = yearlySummaries.stream()
                .map(MonthlySummary::totalIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal yearTotalExpense = yearlySummaries.stream()
                .map(MonthlySummary::totalExpense)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal yearNetBalance = yearTotalIncome.subtract(yearTotalExpense);
        BigDecimal yearSavingsRate = yearTotalIncome.compareTo(BigDecimal.ZERO) > 0
                ? yearNetBalance.multiply(BigDecimal.valueOf(100)).divide(yearTotalIncome, 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        model.addAttribute("yearlySummaries", yearlySummaries);
        model.addAttribute("currentSummary", currentMonthSummary);
        model.addAttribute("previousSummary", previousMonthSummary);
        model.addAttribute("incomeDelta", currentMonthSummary.totalIncome().subtract(previousMonthSummary.totalIncome()));
        model.addAttribute("expenseDelta", currentMonthSummary.totalExpense().subtract(previousMonthSummary.totalExpense()));
        model.addAttribute("categorySummaries", categorySummaries);
        model.addAttribute("yearTotalIncome", yearTotalIncome);
        model.addAttribute("yearTotalExpense", yearTotalExpense);
        model.addAttribute("yearNetBalance", yearNetBalance);
        model.addAttribute("yearSavingsRate", yearSavingsRate);

        model.addAttribute("chartLabels", yearlySummaries.stream().map(MonthlySummary::shortLabel).toList());
        model.addAttribute("chartIncomes", yearlySummaries.stream().map(MonthlySummary::totalIncome).toList());
        model.addAttribute("chartExpenses", yearlySummaries.stream().map(MonthlySummary::totalExpense).toList());
        model.addAttribute("catLabels", categorySummaries.stream().map(CategorySummary::label).toList());
        model.addAttribute("catAmounts", categorySummaries.stream().map(CategorySummary::totalAmount).toList());
        model.addAttribute("catColors", categorySummaries.stream().map(CategorySummary::color).toList());

        model.addAttribute("selectedYear", selectedYear);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("months", Month.values());
        model.addAttribute("years", IntStream.rangeClosed(now.getYear() - 3, now.getYear() + 2).boxed().toList());
        model.addAttribute("activePage", "reports");
        return "reports/index";
    }
}
