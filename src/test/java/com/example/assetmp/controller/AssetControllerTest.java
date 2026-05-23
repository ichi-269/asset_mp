package com.example.assetmp.controller;

import com.example.assetmp.dto.LoginUser;
import com.example.assetmp.entity.Asset;
import com.example.assetmp.exception.ResourceNotFoundException;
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

import org.springframework.dao.DataIntegrityViolationException;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssetService assetService;

    @Test
    @WithAnonymousUser
    void 未認証でアクセス_ログイン画面にリダイレクト() throws Exception {
        mockMvc.perform(get("/assets"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void 認証済みで資産一覧_200を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.findByUserId(1L)).thenReturn(List.of(testAsset()));

        mockMvc.perform(get("/assets").with(user(loginUser)))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/list"))
            .andExpect(model().attributeExists("assets"))
            .andExpect(content().string(containsString("記録月")));
    }

    @Test
    void 他ユーザーの資産編集_404を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.findByIdAndUserId(99L, 1L))
            .thenThrow(new ResourceNotFoundException("not found"));

        mockMvc.perform(get("/assets/99/edit").with(user(loginUser)))
            .andExpect(status().isNotFound());
    }

    @Test
    void POST_assets_正常系_資産一覧にリダイレクト() throws Exception {
        LoginUser loginUser = loginUser(1L);

        mockMvc.perform(post("/assets")
                .with(user(loginUser)).with(csrf())
                .param("amount", "100000")
                .param("category", "株式")
                .param("recordedMonth", "2026-05"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/assets"));
    }

    @Test
    void POST_assets_バリデーションエラー_新規登録画面に戻る() throws Exception {
        LoginUser loginUser = loginUser(1L);

        mockMvc.perform(post("/assets")
                .with(user(loginUser)).with(csrf())
                .param("amount", "")
                .param("category", "")
                .param("recordedMonth", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/new"));
    }

    @Test
    void POST_assets_id_delete_他ユーザーの資産_404を返す() throws Exception {
        LoginUser loginUser = loginUser(1L);
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("not found"))
            .when(assetService).delete(99L, 1L);

        mockMvc.perform(post("/assets/99/delete")
                .with(user(loginUser)).with(csrf()))
            .andExpect(status().isNotFound());
    }

    @Test
    void GET_assets_id_edit_正常系_編集画面にrecordedMonthが反映される() throws Exception {
        LoginUser loginUser = loginUser(1L);
        Asset asset = testAsset();
        when(assetService.findByIdAndUserId(1L, 1L)).thenReturn(asset);

        mockMvc.perform(get("/assets/1/edit").with(user(loginUser)))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/edit"))
            .andExpect(model().attributeExists("assetForm"))
            .andExpect(content().string(containsString("type=\"month\"")));
    }

    @Test
    void POST_assets_id_正常系_資産一覧にリダイレクト() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.findByIdAndUserId(1L, 1L)).thenReturn(testAsset());

        mockMvc.perform(post("/assets/1")
                .with(user(loginUser)).with(csrf())
                .param("amount", "200000")
                .param("category", "債券")
                .param("recordedMonth", "2026-05"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/assets"));
    }

    @Test
    void POST_assets_重複登録_サービスが正常終了_資産一覧にリダイレクト() throws Exception {
        LoginUser loginUser = loginUser(1L);

        // UPSERT により assetService.create() は例外をスローしない（合算して正常終了）
        mockMvc.perform(post("/assets")
                .with(user(loginUser)).with(csrf())
                .param("amount", "50000")
                .param("category", "株式")
                .param("recordedMonth", "2026-05"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/assets"));
    }

    @Test
    void POST_assets_id_重複エラー_編集画面にエラーメッセージを表示() throws Exception {
        LoginUser loginUser = loginUser(1L);
        when(assetService.findByIdAndUserId(1L, 1L)).thenReturn(testAsset());
        doThrow(new DataIntegrityViolationException("duplicate"))
            .when(assetService).update(org.mockito.ArgumentMatchers.any());

        mockMvc.perform(post("/assets/1")
                .with(user(loginUser)).with(csrf())
                .param("amount", "200000")
                .param("category", "株式")
                .param("recordedMonth", "2026-04"))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/edit"))
            .andExpect(content().string(containsString("同じ年月・カテゴリのデータがすでに存在します")));
    }

    @Test
    void POST_assets_不正な年月形式_バリデーションエラー_新規登録画面に戻る() throws Exception {
        LoginUser loginUser = loginUser(1L);

        mockMvc.perform(post("/assets")
                .with(user(loginUser)).with(csrf())
                .param("amount", "100000")
                .param("category", "株式")
                .param("recordedMonth", "2026-13"))
            .andExpect(status().isOk())
            .andExpect(view().name("assets/new"));
    }

    private LoginUser loginUser(Long userId) {
        return new LoginUser(userId, "user1", "password",
            List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    private Asset testAsset() {
        Asset a = new Asset();
        a.setId(1L);
        a.setUserId(1L);
        a.setAmount(BigDecimal.valueOf(100000));
        a.setCategory("現金");
        a.setRecordedDate(LocalDate.now());
        return a;
    }
}
