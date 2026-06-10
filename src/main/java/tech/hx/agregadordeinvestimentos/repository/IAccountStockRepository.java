package tech.hx.agregadordeinvestimentos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hx.agregadordeinvestimentos.entity.AccountStock;
import tech.hx.agregadordeinvestimentos.entity.AccountStockId;


public interface IAccountStockRepository extends JpaRepository<AccountStock, AccountStockId> {}
