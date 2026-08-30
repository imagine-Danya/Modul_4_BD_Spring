import modul_4_BD_Spring.dto.UserCreateRequest;
import modul_4_BD_Spring.dto.UserResponseDTO;
import modul_4_BD_Spring.dto.UserUpdateRequest;
import modul_4_BD_Spring.entity.User;
import modul_4_BD_Spring.exception.UserNotFoundException;
import modul_4_BD_Spring.repository.UserRepository;
import modul_4_BD_Spring.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserCreateRequest createRequest;
    private UserUpdateRequest updateRequest;
    private User mockUser;

    @BeforeEach
    void setUp() {
        createRequest = new UserCreateRequest("Иван Иванов", "ivan@test.com", 25);
        updateRequest = new UserUpdateRequest("Пётр Петров", "petr@test.com", 30);

        mockUser = new User("Иван Иванов", "ivan@test.com", 25);
        mockUser.setId(1L);
    }

    @Test
    void createUser_Success() {
        when(userRepository.existsByEmail("ivan@test.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        UserResponseDTO result = userService.createUser(createRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("ivan@test.com", result.getEmail());
        assertEquals("Иван Иванов", result.getName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByEmail("ivan@test.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(createRequest));

        assertTrue(ex.getMessage().contains("уже существует"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        UserResponseDTO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void getAllUsers_Success() {
        User user2 = new User("Мария", "maria@test.com", 22);
        user2.setId(2L);

        when(userRepository.findAll()).thenReturn(List.of(mockUser, user2));

        List<UserResponseDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
    }

    @Test
    void updateUser_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(userRepository.findByEmail("petr@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponseDTO result = userService.updateUser(1L, updateRequest);

        assertEquals("Пётр Петров", result.getName());
        assertEquals("petr@test.com", result.getEmail());
        assertEquals(30, result.getAge());
    }

    @Test
    void updateUser_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(99L, updateRequest));
    }

    @Test
    void deleteUser_Success() {
        when(userRepository.existsById(1L)).thenReturn(true);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteUser_NotFound_ThrowsException() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(99L));
    }
}
