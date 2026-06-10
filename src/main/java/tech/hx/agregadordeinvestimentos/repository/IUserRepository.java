package tech.hx.agregadordeinvestimentos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tech.hx.agregadordeinvestimentos.entity.User;

import java.util.UUID;

@Repository
public interface IUserRepository extends JpaRepository<User, UUID> { }
