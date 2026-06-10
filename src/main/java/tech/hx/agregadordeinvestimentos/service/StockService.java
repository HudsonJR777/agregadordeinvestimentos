package tech.hx.agregadordeinvestimentos.service;

import org.springframework.stereotype.Service;
import tech.hx.agregadordeinvestimentos.dto.CreateStockDto;
import tech.hx.agregadordeinvestimentos.entity.Stock;
import tech.hx.agregadordeinvestimentos.repository.IStockRepository;

@Service
public class StockService {
    private final IStockRepository stockRepository;

    public StockService(IStockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }


    public void createStock(CreateStockDto createStockDto) {

        // DTO -> ENTITY
        var stock = new Stock(
                createStockDto.stockId(),
                createStockDto.description()
        );

        stockRepository.save(stock);
    }
}
