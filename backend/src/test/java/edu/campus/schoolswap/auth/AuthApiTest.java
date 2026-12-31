package edu.campus.schoolswap.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthApiTest {
    private static final String ADMIN_PASSWORD = java.util.Objects.requireNonNull(
            System.getenv("SCHOOLSWAP_ADMIN_PASSWORD"), "SCHOOLSWAP_ADMIN_PASSWORD must be set for tests");

    @Autowired
    private MockMvc mvc;

    @Test
    void registersAStudentAndDoesNotExposePassword() throws Exception {
        var registration = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"linxia","password":"CampusPass9!","displayName":"林夏","phone":"13800138000"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("linxia"))
                .andExpect(jsonPath("$.displayName").value("林夏"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        var session = registration.andReturn().getRequest().getSession(false);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/users/me")
                        .session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("linxia"));
    }

    @Test
    void loginProfileAndLogoutUseTheSameSession() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student1","password":"CampusPass9!","displayName":"小李","phone":"13800138001"}
                                """))
                .andExpect(status().isCreated());

        var login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student1","password":"CampusPass9!"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        var session = login.getRequest().getSession(false);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/users/me")
                        .session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("student1"));
        mvc.perform(post("/api/v1/auth/logout")
                        .session((org.springframework.mock.web.MockHttpSession) session))
                .andExpect(status().isNoContent());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminCanDisableAnAccountAndDisabledUsersLoseAccess() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student2","password":"CampusPass9!","displayName":"小王","phone":"13800138002"}
                                """))
                .andExpect(status().isCreated());
        var studentSession = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student2","password":"CampusPass9!"}
                                """))
                .andReturn().getRequest().getSession(false);
        var adminSession = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"%s"}
                                """.formatted(ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/admin/users")
                        .session((org.springframework.mock.web.MockHttpSession) studentSession))
                .andExpect(status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                "/api/v1/admin/users/" + studentSession.getAttribute("userId") + "/status")
                        .session((org.springframework.mock.web.MockHttpSession) adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":false}"))
                .andExpect(status().isNoContent());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/users/me")
                        .session((org.springframework.mock.web.MockHttpSession) studentSession))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student2","password":"CampusPass9!"}
                                """))
                .andExpect(status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
                                "/api/v1/admin/users/" + studentSession.getAttribute("userId") + "/status")
                        .session((org.springframework.mock.web.MockHttpSession) adminSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\":true}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student2","password":"CampusPass9!"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void studentCanUpdateTheirOwnProfile() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student3","password":"CampusPass9!","displayName":"初始昵称","phone":"13800138003"}
                                """))
                .andExpect(status().isCreated());
        var session = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"student3","password":"CampusPass9!"}
                                """))
                .andReturn().getRequest().getSession(false);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/users/me")
                        .session((org.springframework.mock.web.MockHttpSession) session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"新昵称","phone":"13900138003"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("新昵称"))
                .andExpect(jsonPath("$.phone").value("13900138003"));
    }

    @Test
    void rejectsInvalidRegistrationAndDuplicateUsername() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"bad name\",\"password\":\"short\",\"displayName\":\"x\",\"phone\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENT"));
        String body = """
                {"username":"sameuser","password":"CampusPass9!","displayName":"同名用户","phone":"13800138004"}
                """;
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USERNAME_TAKEN"));
    }
}
