package tech.hx.agregadordeinvestimentos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hx.agregadordeinvestimentos.entity.BillingAddress;

import java.util.UUID;

public interface IBillingAddressRepository extends JpaRepository<BillingAddress, UUID> {}
