package org.example.course.rest;

import org.example.course.config.SecurityConfig;
import org.example.course.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Verifie le contrat de validation (section 6) : 400 avec la liste champ -> message.
@WebMvcTest(EmployeeRestController.class)
@Import(SecurityConfig.class)
class EmployeeRestControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    // Voir EmployeeRestControllerSecurityTest : DataSource mockee, requise par le bean JdbcUserDetailsManager.
    @MockitoBean
    private DataSource dataSource;

    @Test
    @WithMockUser(roles = "MANAGER")
    void addEmployee_corpsInvalide_renvoie400AvecLesChamps() throws Exception {
        String corpsInvalide = "{\"firstName\":\"\",\"lastName\":\"Dupont\",\"email\":\"pas-un-email\"}";

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpsInvalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
