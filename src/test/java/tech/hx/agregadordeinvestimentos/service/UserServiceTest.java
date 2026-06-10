package tech.hx.agregadordeinvestimentos.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.hx.agregadordeinvestimentos.dto.CreateUserDto;
import tech.hx.agregadordeinvestimentos.dto.UpdateUserDto;
import tech.hx.agregadordeinvestimentos.entity.User;
import tech.hx.agregadordeinvestimentos.repository.IUserRepository;

import java.time.Instant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {



    @Mock
    private IUserRepository userRepository;

    @Captor
    private ArgumentCaptor<User> userArgumentCaptor;

    @Captor
    private ArgumentCaptor<UUID> uuidArgumentCaptor;

    @InjectMocks
    private UserService userService;

    @Nested
    class CreateUser {

        @Test
        @DisplayName("Should create a user with success")
        void shouldCreateAUserWithSuccess() {

            // Arrange
            var input = new CreateUserDto(
                    "username",
                    "email@email.com",
                    "password123"
            );

            var user = new User(
                    "username",
                    "email@email.com",
                    "password123",
                    Instant.now(),
                    null
            );

            user.setUserId(UUID.randomUUID());

            when(userRepository.save(userArgumentCaptor.capture()))
                    .thenReturn(user);

            // Act
            var output = userService.createUser(input);

            // Assert
            assertNotNull(output);

            assertEquals(user.getUserId(), output.userId());
            assertEquals(user.getUsername(), output.username());
            assertEquals(user.getEmail(), output.email());

            verify(userRepository, times(1))
                    .save(any(User.class));
        }

        @Test
        @DisplayName("Should throw exception when error occurs")
        void shouldThrowExceptionWhenErrorOccurs() {
            // Arrange
            var input = new CreateUserDto(
                    "username",
                    "email@email.com",
                    "password123"
            );

            when(userRepository.save(any(User.class)))
                    .thenThrow(new RuntimeException());

            // Act + Assert
            assertThrows(RuntimeException.class, () -> {
                userService.createUser(input);
            });

            verify(userRepository, times(1))
                    .save(any(User.class));
        }
    }

    @Nested
    class getUserById {

        @Test
        @DisplayName("Should get user by id with success when optional is present")
        void shouldGetUserByIdWithSuccessWhenOptionalIsPresent() {
            //Arrange
            var user = new User(
                    "username",
                    "email@email.com",
                    "password123",
                    Instant.now(),
                    null
            );

            user.setUserId(UUID.randomUUID());
            when(userRepository.findById(uuidArgumentCaptor.capture())).thenReturn(Optional.of(user));

            //Act
            var output = userService.getUserById(user.getUserId().toString());

            // Assert
            assertTrue(output.isPresent());
            assertEquals(user.getUserId(), uuidArgumentCaptor.getValue());

        }

        @Test
        @DisplayName("Should get user by id with success when optional is empty")
        void shouldGetUserByIdWithSuccessWhenOptionalIsEmpty() {
            //Arrange

            var userId = UUID.randomUUID();

            when(userRepository.findById(uuidArgumentCaptor.capture())).thenReturn(Optional.empty());

            //Act
            var output = userService.getUserById(userId.toString());

            // Assert
            assertTrue(output.isEmpty());
            Assertions.assertEquals(userId, uuidArgumentCaptor.getValue());

        }
    }

    @Nested
    class listUsers {

        @Test
        @DisplayName("Should return all users with success")
        void shouldReturnAllUsersWithSuccess() {
            //Arrange
            var user = new User(
                    "username",
                    "email@email.com",
                    "password123",
                    Instant.now(),
                    null
            );

            var userList = List.of(user);

            when(userRepository.findAll()).thenReturn(userList);

            //Act
            var output = userService.listUsers();

            //Assert
            assertTrue(output.contains(user));
            assertNotNull(output);
            assertEquals(userList.size(), output.size());
        }

    }

    @Nested
    class deleteById {

        @Test
        @DisplayName("Should delete user with success when user exists")
        void shouldDeleteUserWithSuccessWhenUserExists() {
            // Arrange
            var user = new User(
                    "username",
                    "email@email.com",
                    "password123",
                    Instant.now(),
                    null
            );

            doReturn(true).when(userRepository).existsById(uuidArgumentCaptor.capture());
            doNothing().when(userRepository).deleteById(uuidArgumentCaptor.capture());

            var userId = UUID.randomUUID();

            // Act
            userService.deleteUserById(userId.toString());

            // Assert
            var idList = uuidArgumentCaptor.getAllValues();
            assertEquals(userId, idList.get(0));
            assertEquals(userId, idList.get(1));

            verify(userRepository, times(1)).existsById(idList.get(0));
            verify(userRepository, times(1)).deleteById(idList.get(1));
        }

        @Test
        @DisplayName("Should not delete user when user NOT exists")
        void shouldNotDeleteUserWhenUserNotExists() {

            // Arrange
            var userId = UUID.randomUUID();

            doReturn(false)
                    .when(userRepository)
                    .existsById(uuidArgumentCaptor.capture());

            // Act + Assert
            var exception = assertThrows(RuntimeException.class, () ->
                    userService.deleteUserById(userId.toString())
            );

            assertEquals(
                    "Usuário não encontrato na base de dados",
                    exception.getMessage()
            );

            assertEquals(userId, uuidArgumentCaptor.getValue());

            verify(userRepository).existsById(any());
            verify(userRepository, never()).deleteById(any());
        }
    }

    @Nested
    class updateUserById {
        @Test
        @DisplayName("Should update user by id when user exists and username and password is filled")
        void shouldUpdateUserByIdWhenUserExistsAndUsernameAndPasswordIsFilled() {
            // Arrange
            var userId = UUID.randomUUID();

            var updateUserDto = new UpdateUserDto("newUsername", "newPassword");

            var user = new User(
                    "username",
                    "email@email.com",
                    "password123",
                    Instant.now(),
                    null
            );

            doReturn(Optional.of(user)).when(userRepository).findById(uuidArgumentCaptor.capture());
            doReturn(user).when(userRepository).save(userArgumentCaptor.capture());

            // Act
            userService.updateUserById(userId.toString(), updateUserDto);

            // Assert
            assertEquals(userId, uuidArgumentCaptor.getValue());

            var userCaptured = userArgumentCaptor.getValue();

            assertEquals(updateUserDto.username(), userCaptured.getUsername());
            assertEquals(updateUserDto.password(), userCaptured.getPassword());

            verify(userRepository, times(1)).findById(uuidArgumentCaptor.getValue());
            verify(userRepository, times(1)).save(user);

        }

        @Test
        @DisplayName("Should not update user by id when user NOT exists")
        void shouldNotUpdateUserByIdWhenUserNorExists() {
            // Arrange
            var userId = UUID.randomUUID();

            var updateUserDto = new UpdateUserDto("newUsername", "newPassword");

//            var user = new User(
//                    "username",
//                    "email@email.com",
//                    "password123",
//                    Instant.now(),
//                    null
//            );

            doReturn(Optional.empty()).when(userRepository).findById(uuidArgumentCaptor.capture());

            // Act
            userService.updateUserById(userId.toString(), updateUserDto);

            // Assert
            assertEquals(userId, uuidArgumentCaptor.getValue());

//            var userCaptured = userArgumentCaptor.getValue();
//
//            assertEquals(updateUserDto.username(), userCaptured.getUsername());
//            assertEquals(updateUserDto.password(), userCaptured.getPassword());

            verify(userRepository, times(1)).findById(uuidArgumentCaptor.getValue());
            verify(userRepository, times(0   )).save(any());

        }
    }

}