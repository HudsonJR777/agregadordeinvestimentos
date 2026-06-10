package tech.hx.agregadordeinvestimentos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tech.hx.agregadordeinvestimentos.entity.Stock;


public interface IStockRepository extends JpaRepository<Stock, String> {}
