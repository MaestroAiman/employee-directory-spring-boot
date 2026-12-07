package org.example.course.rest;

import org.example.course.config.SecurityConfig;
import org.example.course.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

// Verifie uniquement les regles d'autorisation de SecurityConfig : @WithMockUser simule un utilisateur
// deja authentifie avec un role donne, sans jamais interroger la base (pas de test d'integration).
@WebMvcTest(EmployeeRestController.class)
@Import(SecurityConfig.class)
class EmployeeRestControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    // JdbcUserDetailsManager (bean de SecurityConfig) a besoin d'une DataSource pour etre construit ;
    // on la simule car ces tests n'authentifient jamais via la base.
    @MockitoBean
    private DataSource dataSource;

    @Test
    void getEmployees_sansAuthentification_renvoie401() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void deleteEmployee_roleInsuffisant_renvoie403() throws Exception {
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void getEmployees_roleEmployee_renvoie200() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteEmployee_roleAdmin_renvoie204() throws Exception {
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());
    }
}
