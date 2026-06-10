package tech.hx.agregadordeinvestimentos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.hx.agregadordeinvestimentos.dto.AccountStockResponseDto;
import tech.hx.agregadordeinvestimentos.dto.AssociateAccountStockDto;
import tech.hx.agregadordeinvestimentos.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/{accountId}/stocks")
    public ResponseEntity<Void> associateStock(@PathVariable("accountId") String accountId, @RequestBody AssociateAccountStockDto associateAccountStockDto) {
        accountService.associateStock(accountId, associateAccountStockDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{accountId}/stocks")
    public ResponseEntity<List<AccountStockResponseDto>> listAssociateStock(@PathVariable("accountId") String accountId) {
        var stocks =  accountService.listsStock(accountId);
        return ResponseEntity.ok(stocks);
    }

}
