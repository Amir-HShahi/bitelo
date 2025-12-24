package dev.burgerman.bitelo.services;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class CentralWalletInitializer implements ApplicationRunner {
    private final CentralWalletService centralWalletService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        centralWalletService.initializeCentralWallet();
    }
}
