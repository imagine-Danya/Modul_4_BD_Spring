import modul_4_BD_Spring.controller.UserController;
import modul_4_BD_Spring.dto.UserCreateRequest;
import modul_4_BD_Spring.dto.UserResponseDTO;
import modul_4_BD_Spring.dto.UserUpdateRequest;
import modul_4_BD_Spring.exception.UserNotFoundException;
import modul_4_BD_Spring.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createUser_Success() throws Exception {
        UserCreateRequest request = new UserCreateRequest("Иван", "ivan@test.com", 25);
        UserResponseDTO response = new UserResponseDTO(1L, "Иван", "ivan@test.com", 25, LocalDateTime.now());

        when(userService.createUser(any(UserCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@test.com"));

        verify(userService, times(1)).createUser(any(UserCreateRequest.class));
    }

    @Test
    void createUser_InvalidEmail_Returns400() throws Exception {
        UserCreateRequest request = new UserCreateRequest("Иван", "bad-email", 25);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    void createUser_EmptyName_Returns400() throws Exception {
        UserCreateRequest request = new UserCreateRequest("", "ivan@test.com", 25);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserById_Success() throws Exception {
        UserResponseDTO response = new UserResponseDTO(1L, "Иван", "ivan@test.com", 25, LocalDateTime.now());
        when(userService.getUserById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"));
    }

    @Test
    void getUserById_NotFound_Returns404() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Пользователь с id=99 не найден"));
    }

    @Test
    void getAllUsers_Success() throws Exception {
        UserResponseDTO u1 = new UserResponseDTO(1L, "Иван", "i@test.com", 25, LocalDateTime.now());
        UserResponseDTO u2 = new UserResponseDTO(2L, "Мария", "m@test.com", 22, LocalDateTime.now());
        when(userService.getAllUsers()).thenReturn(List.of(u1, u2));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Иван"))
                .andExpect(jsonPath("$[1].name").value("Мария"));
    }

    @Test
    void updateUser_Success() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest("Пётр", "petr@test.com", 30);
        UserResponseDTO response = new UserResponseDTO(1L, "Пётр", "petr@test.com", 30, LocalDateTime.now());

        when(userService.updateUser(eq(1L), any(UserUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Пётр"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    void updateUser_NotFound_Returns404() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest("Пётр", "petr@test.com", 30);
        when(userService.updateUser(eq(99L), any())).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(put("/api/users/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void deleteUser_NotFound_Returns404() throws Exception {
        doThrow(new UserNotFoundException(99L)).when(userService).deleteUser(99L);

        mockMvc.perform(delete("/api/users/99"))
                .andExpect(status().isNotFound());
    }
}