package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.dto.AccountStatsDto;
import io.github.kizerbo.autovenditapermutaapi.service.AccountService;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;


    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }


    @GetMapping("/stats")
    public AccountStatsDto getStats(Principal principal) {

        String username = principal.getName();

        return accountService.getStats(username);
    }
}
