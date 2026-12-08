
package com.servicehub.controller;

import com.servicehub.model.User;
import com.servicehub.security.JwtService;
import com.servicehub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    @Test
    void deveRetornarTokenAoFazerLogin() throws Exception {

        UserService userService = mock(UserService.class);
        JwtService jwtService = mock(JwtService.class);

        User user = new User();
        user.setEmail("teste@example.com");

        when(userService.authenticate(any())).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("token-teste");

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthController(userService, jwtService))
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "teste@example.com",
                                  "password": "SenhaTeste123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token-teste"));

        verify(userService).authenticate(any());
        verify(jwtService).generateToken(user);
    }
}
