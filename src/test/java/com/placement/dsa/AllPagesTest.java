package com.placement.dsa;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AllPagesTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testAllStudentPages() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/register")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/problems")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/problems?search=Two&difficulty=Easy&topic=Arrays")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/solve/1")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/daily-challenge")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/companies")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/companies/amazon")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/aptitude")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/aptitude/history")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/mock-interview")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/ai-assistant")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/paper-generator")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/saved-papers")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/portfolio")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/account")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/progress")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/privacy-policy")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/terms")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/help")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/faq")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
    }

    @Test
    void testPublicPagesWithoutAuth() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/companies")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/companies/amazon")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/register")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/privacy-policy")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/terms")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/help")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
        mockMvc.perform(get("/faq")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("site-footer")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAllAdminPages() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/problems")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/users")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/companies")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/papers")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/aptitude")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/account")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
        mockMvc.perform(get("/admin/settings")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("site-footer"))));
    }
}
