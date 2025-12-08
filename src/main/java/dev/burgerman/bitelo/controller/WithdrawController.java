package dev.burgerman.bitelo.controller;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/withdraws")
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Withdraw Management", description = "Endpoints to manage withdrawals from user wallet")
public class WithdrawController {

}
