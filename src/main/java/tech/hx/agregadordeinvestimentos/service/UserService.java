package tech.hx.agregadordeinvestimentos.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tech.hx.agregadordeinvestimentos.dto.*;
import tech.hx.agregadordeinvestimentos.entity.Account;
import tech.hx.agregadordeinvestimentos.entity.BillingAddress;
import tech.hx.agregadordeinvestimentos.entity.User;
import tech.hx.agregadordeinvestimentos.repository.IAccountRepository;
import tech.hx.agregadordeinvestimentos.repository.IBillingAddressRepository;
import tech.hx.agregadordeinvestimentos.repository.IUserRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final IUserRepository userRepository;

    private final IAccountRepository accountRepository;

    private final IBillingAddressRepository billingAddressRepository;

    public UserService(IUserRepository userRepository, IAccountRepository accountRepository, IBillingAddressRepository billingAddressRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.billingAddressRepository = billingAddressRepository;

    }

    public UserResponseDto createUser(CreateUserDto createUserDto) {

        var user = new User(
                createUserDto.username(),
                createUserDto.email(),
                createUserDto.password(),
                Instant.now(),
                null
        );

        var userSaved = userRepository.save(user);

        return new UserResponseDto(
                userSaved.getUserId(),
                userSaved.getUsername(),
                userSaved.getEmail()
        );
    }

    public Optional<User> getUserById(String userId) {
       return userRepository.findById(UUID.fromString(userId));
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public void updateUserById(String userId, UpdateUserDto updateUserDto) {
        var id = UUID.fromString(userId);
        var userEntity = userRepository.findById(id);

        if(userEntity.isPresent()) {
            var user = userEntity.get();

            if(updateUserDto.username() != null) {
                user.setUsername(updateUserDto.username());
            }

            if(updateUserDto.password() != null) {
                user.setPassword(updateUserDto.password());
            }

            userRepository.save(user);
        }
    }

    public void deleteUserById(String userId) {
        var id = UUID.fromString(userId);
        var userExists = userRepository.existsById(id);

        if(userExists) {
            userRepository.deleteById(id);
        } else {
            throw new RuntimeException("Usuário não encontrato na base de dados");
        }

    }

    public void createAccount(String userId, CreateAccountDto createAccountDto) {
        var user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // DTO -> ENTITY
        var account = new Account(
                user,
                null,
                createAccountDto.description(),
                new ArrayList<>()
        );

        var accountCreated = accountRepository.save(account);

        var billingAddress = new BillingAddress(
                accountCreated.getAccount_id(),
                createAccountDto.street(),
                createAccountDto.number(),
                account
        );

        billingAddressRepository.save(billingAddress);

    }

    public List<AccountResponseDto> listAccounts(String userId) {
        var user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

      return user.getAccounts()
                .stream()
                .map(ac -> new AccountResponseDto(ac.getAccount_id().toString(), ac.getDescription()))
                .toList();
    }
}
