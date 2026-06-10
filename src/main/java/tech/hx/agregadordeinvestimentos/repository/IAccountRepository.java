package tech.hx.agregadordeinvestimentos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hx.agregadordeinvestimentos.entity.Account;

import java.util.UUID;

public interface IAccountRepository extends JpaRepository<Account, UUID> {}
