package com.example.assetmp.controller;

import com.example.assetmp.exception.DuplicateUsernameException;
import com.example.assetmp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void GET_register_200を返す() throws Exception {
        mockMvc.perform(get("/register"))
            .andExpect(status().isOk())
            .andExpect(view().name("register"));
    }

    @Test
    void POST_register_正常系_ログイン画面にリダイレクト() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("username", "newuser")
                .param("password", "password123")
                .param("passwordConfirm", "password123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login?registered"));

        verify(userService).register("newuser", "password123");
    }

    @Test
    void POST_register_バリデーションエラー_フォームに戻る() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("username", "ab")       // 3文字未満
                .param("password", "short")    // 8文字未満
                .param("passwordConfirm", "short"))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(model().attributeHasFieldErrors("userRegistrationForm", "username", "password"));
    }

    @Test
    void POST_register_パスワード不一致_フォームに戻る() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                .param("username", "validuser")
                .param("password", "password123")
                .param("passwordConfirm", "different123"))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(model().attributeHasFieldErrors("userRegistrationForm", "passwordConfirm"));
    }

    @Test
    void POST_register_ユーザー名重複_フォームに戻る() throws Exception {
        doThrow(new DuplicateUsernameException("dupuser"))
            .when(userService).register(any(), any());

        mockMvc.perform(post("/register").with(csrf())
                .param("username", "dupuser")
                .param("password", "password123")
                .param("passwordConfirm", "password123"))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(model().attributeHasFieldErrors("userRegistrationForm", "username"));
    }

    @Test
    void POST_register_CSRFトークンなし_403を返す() throws Exception {
        mockMvc.perform(post("/register")
                .param("username", "newuser")
                .param("password", "password123")
                .param("passwordConfirm", "password123"))
            .andExpect(status().isForbidden());
    }
}
