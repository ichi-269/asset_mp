package com.example.assetmp.controller;

import com.example.assetmp.dto.LoginUser;
import com.example.assetmp.service.AssetService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final AssetService assetService;

    public DashboardController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public String dashboard(
            @AuthenticationPrincipal LoginUser loginUser,
            @RequestParam(defaultValue = "all") String period,
            Model model) {

        Long userId = loginUser.getUserId();
        model.addAttribute("totalAmount", assetService.sumLatestMonthByUserId(userId));
        model.addAttribute("latestMonth", assetService.findLatestRecordedDate(userId));
        model.addAttribute("categorySummaries", assetService.sumCategoryLatestMonthByUserId(userId));
        model.addAttribute("monthlyTotals", assetService.sumByMonthAndPeriod(userId, period));
        model.addAttribute("periodSummaries", assetService.sumMonthlyPeriodByPeriod(userId, period));
        model.addAttribute("period", period);
        return "dashboard";
    }
}
