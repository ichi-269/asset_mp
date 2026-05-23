package com.example.assetmp.controller;

import com.example.assetmp.dto.CategorySummary;
import com.example.assetmp.dto.LoginUser;
import com.example.assetmp.dto.MonthlyTotal;
import com.example.assetmp.dto.PeriodSummary;
import com.example.assetmp.service.AssetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssetService assetService;

    @Test
    @WithAnonymousUser
    void 未認証でアクセス_ログイン画面にリダイレクト() throws Exception {
        mockMvc.perform(get("/dashboard"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void 認証済みでダッシュボード_200を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        setupServiceMocks(1L, "all");

        mockMvc.perform(get("/dashboard").with(user(loginUser)))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists("totalAmount"))
            .andExpect(model().attributeExists("categorySummaries"))
            .andExpect(model().attributeExists("monthlyTotals"))
            .andExpect(model().attributeExists("periodSummaries"))
            .andExpect(model().attribute("period", "all"));
    }

    @Test
    void periodLastYear_200を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        setupServiceMocks(1L, "last_year");

        mockMvc.perform(get("/dashboard").param("period", "last_year").with(user(loginUser)))
            .andExpect(status().isOk())
            .andExpect(model().attribute("period", "last_year"));
    }

    @Test
    void latestMonthがnull_データなし表示_200を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.sumLatestMonthByUserId(1L)).thenReturn(BigDecimal.ZERO);
        when(assetService.findLatestRecordedDate(1L)).thenReturn(null);
        when(assetService.sumCategoryLatestMonthByUserId(1L)).thenReturn(List.of());
        when(assetService.sumByMonthAndPeriod(1L, "all")).thenReturn(List.of());
        when(assetService.sumMonthlyPeriodByPeriod(1L, "all")).thenReturn(List.of());

        mockMvc.perform(get("/dashboard").with(user(loginUser)))
            .andExpect(status().isOk())
            .andExpect(model().attributeExists("totalAmount"))
            .andExpect(model().attribute("latestMonth", (Object) null));
    }

    @Test
    void periodが不正な値_400を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.sumLatestMonthByUserId(1L)).thenReturn(BigDecimal.valueOf(500000));
        when(assetService.findLatestRecordedDate(1L)).thenReturn(LocalDate.of(2026, 5, 1));
        when(assetService.sumCategoryLatestMonthByUserId(1L)).thenReturn(List.of());
        when(assetService.sumByMonthAndPeriod(eq(1L), eq("invalid")))
            .thenThrow(new IllegalArgumentException("Invalid period: invalid"));

        mockMvc.perform(get("/dashboard").param("period", "invalid").with(user(loginUser)))
            .andExpect(status().isBadRequest());
    }

    private void setupServiceMocks(Long userId, String period) {
        when(assetService.sumLatestMonthByUserId(userId)).thenReturn(BigDecimal.valueOf(500000));
        when(assetService.findLatestRecordedDate(userId)).thenReturn(LocalDate.of(2026, 5, 1));

        CategorySummary cat = new CategorySummary();
        cat.setCategory("現金");
        cat.setTotalAmount(BigDecimal.valueOf(500000));
        when(assetService.sumCategoryLatestMonthByUserId(userId)).thenReturn(List.of(cat));

        MonthlyTotal monthly = new MonthlyTotal();
        monthly.setLabel("2026-05");
        monthly.setTotalAmount(BigDecimal.valueOf(500000));
        when(assetService.sumByMonthAndPeriod(userId, period)).thenReturn(List.of(monthly));

        PeriodSummary periodSummary = new PeriodSummary();
        periodSummary.setLabel("2026-05");
        periodSummary.setCategory("現金");
        periodSummary.setTotalAmount(BigDecimal.valueOf(500000));
        when(assetService.sumMonthlyPeriodByPeriod(userId, period)).thenReturn(List.of(periodSummary));
    }

    private LoginUser loginUser(Long userId) {
        return new LoginUser(userId, "user1", "password",
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }
}
