package tech.hx.agregadordeinvestimentos.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tech.hx.agregadordeinvestimentos.dto.AccountStockResponseDto;
import tech.hx.agregadordeinvestimentos.dto.AssociateAccountStockDto;
import tech.hx.agregadordeinvestimentos.entity.AccountStock;
import tech.hx.agregadordeinvestimentos.entity.AccountStockId;
import tech.hx.agregadordeinvestimentos.repository.IAccountRepository;
import tech.hx.agregadordeinvestimentos.repository.IAccountStockRepository;
import tech.hx.agregadordeinvestimentos.repository.IStockRepository;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final IAccountRepository accountRepository;
    private final IStockRepository stockRepository;
    private final IAccountStockRepository accountStockRepository;

    public AccountService(IAccountRepository accountRepository, IStockRepository stockRepository, IAccountStockRepository accountStockRepository) {
        this.accountRepository = accountRepository;
        this.stockRepository = stockRepository;
        this.accountStockRepository = accountStockRepository;
    }

    public void associateStock(String accountId, AssociateAccountStockDto associateAccountStockDto) {
        var account = accountRepository.findById(UUID.fromString(accountId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        var stock = stockRepository.findById(associateAccountStockDto.stockId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // DTO -> ENTITY
        var id = new AccountStockId(account.getAccount_id(), stock.getStockId());
        var entity = new AccountStock(
                id,
                account,
                stock,
                associateAccountStockDto.quantity()
        );

        accountStockRepository.save(entity);
    }

    public List<AccountStockResponseDto> listsStock(String accountId) {
        var account = accountRepository.findById(UUID.fromString(accountId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return account.getAccountStocks()
                .stream()
                .map(as -> new AccountStockResponseDto(as.getStock().getStockId(), as.getQuantity(), 0.0))
                .toList();
    }
}
