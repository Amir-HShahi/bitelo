package dev.burgerman.bitelo.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dev.burgerman.bitelo.mapper.AccountBalanceMapper;
import dev.burgerman.bitelo.mapper.LedgerMapper;
import dev.burgerman.bitelo.model.AccountBalance;
import dev.burgerman.bitelo.model.DepositWallet;
import dev.burgerman.bitelo.model.LedgerEntry;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.annotation.swagger.ApiUnauthorizedResponse;
import dev.burgerman.bitelo.model.dto.AccountBalanceResponse;
import dev.burgerman.bitelo.model.dto.DepositAddressResponse;
import dev.burgerman.bitelo.model.dto.LedgerResponse;
import dev.burgerman.bitelo.model.dto.NetworkFeeRequest;
import dev.burgerman.bitelo.model.dto.NetworkFeeResponse;
import dev.burgerman.bitelo.model.dto.WithdrawRequest;
import dev.burgerman.bitelo.model.dto.WithdrawResponse;
import dev.burgerman.bitelo.model.enums.LedgerType;
import dev.burgerman.bitelo.services.LedgerEntryService;
import dev.burgerman.bitelo.services.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/api/wallet")
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Wallet Management", description = "Endpoints for managing wallet deposits and withdrawals")
public class WalletController {
	private final WalletService walletService;
	private final LedgerEntryService ledgerEntryService;

	@GetMapping("/balance")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "Current wallet balance returned successfully")
	@Operation(summary = "Wallet Balance", description = "Returns the current wallet balance of the authenticated user")
	public AccountBalanceResponse getBalance(@AuthenticationPrincipal User user) {
		log.info("Received balance request for user: {}", user.getId());
		AccountBalance accountBalance = user.getBalance();
		return AccountBalanceMapper.toAccountBalanceResponse(accountBalance);
	}

	@GetMapping("/transactions")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "List of transactions returned successfully")
	@Operation(summary = "List Transactions", description = "Returns a list of all ledger transactions for the authenticated user")
	public List<LedgerResponse> listTransactions(
			@AuthenticationPrincipal User user) {
		log.info("Listing all transactions for user: {}", user.getId());
		List<LedgerEntry> ledgerEntries = ledgerEntryService.getLedgerEntriesByUser(user);
		return ledgerEntries.stream()
				.map(LedgerMapper::toLedgerResponse)
				.toList();
	}

	@GetMapping("/deposit-address")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "Deposit address returned successfully")
	@Operation(summary = "Deposit address", description = "Returns the deposit address of current authenticated user")
	public DepositAddressResponse deposit(
			@AuthenticationPrincipal User user) {
		log.info("Received deposit address request of user: {}", user.getId());
		DepositWallet depositWallet = user.getDepositWallet();
		return new DepositAddressResponse(depositWallet.getBlockchainAddress());
	}

	@PostMapping("/withdraw")
	@ResponseStatus(HttpStatus.ACCEPTED)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "202", description = "Withdraw request accepted for processing")
	@Operation(summary = "Withdraw funds", description = "Creates a withdrawal transaction for the authenticated user")
	public WithdrawResponse withdraw(
			@AuthenticationPrincipal User user,
			@Valid @RequestBody WithdrawRequest request) {
		log.info("Received withdraw request from user: {}", user.getId());
		return walletService.processWithdrawRequest(user, request);
	}

	@PostMapping("/estimate-fee")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "Network fee calculated successfully")
	@Operation(summary = "Calculate Network Fee", description = "Calculates the network fee for a withdrawal transaction")
	public NetworkFeeResponse getNetworkFee(
			@AuthenticationPrincipal User user,
			@Valid @RequestBody NetworkFeeRequest request) {
		log.info("Received network fee request");
		BigDecimal fee = walletService.calculateNetworkFee(request);
		return NetworkFeeResponse.builder()
				.destinationAddress(request.destinationAddress())
				.amount(request.amount())
				.networkFee(fee)
				.build();

	}

	@GetMapping("/deposits")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "List of deposit transactions returned successfully")
	@Operation(summary = "List Deposits", description = "Returns a list of deposit transactions for the authenticated user")
	public List<LedgerResponse> listDeposits(
			@AuthenticationPrincipal User user) {
		log.info("Listing deposits for user: {}", user.getId());
		List<LedgerEntry> ledgerEntries = ledgerEntryService.getLedgerEntriesByUserAndType(user, LedgerType.DEPOSIT);
		return ledgerEntries.stream()
				.map(LedgerMapper::toLedgerResponse)
				.toList();
	}

	@GetMapping("/deposits/{ledgerEntryId}")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "Deposit transaction returned successfully")
	@Operation(summary = "Get Deposit", description = "Returns a deposit transaction for the authenticated user")
	public LedgerResponse getDeposit(
			@AuthenticationPrincipal User user,
			@PathVariable UUID ledgerEntryId) {
		log.info("Listing deposits for user: {}", user.getId());
		LedgerEntry ledgerEntry = ledgerEntryService.getDepositLedgerById(ledgerEntryId);
		return LedgerMapper.toLedgerResponse(ledgerEntry);
	}

	@GetMapping("/withdrawals")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "List of withdrawal transactions returned successfully")
	@Operation(summary = "List Withdrawals", description = "Returns a list of withdrawal transactions for the authenticated user")
	public List<LedgerResponse> listWithdrawals(
			@AuthenticationPrincipal User user) {
		log.info("Listing withdrawals for user: {}", user.getId());
		List<LedgerEntry> ledgerEntries = ledgerEntryService.getLedgerEntriesByUserAndType(user, LedgerType.WITHDRAWAL);
		return ledgerEntries.stream()
				.map(LedgerMapper::toLedgerResponse)
				.toList();
	}

	@GetMapping("/withdrawals/{ledgerEntryId}")
	@ResponseStatus(HttpStatus.OK)
	@ApiUnauthorizedResponse
	@ApiResponse(responseCode = "200", description = "Withdrawal transaction returned successfully")
	@Operation(summary = "Get Withdrawal", description = "Returns a withdrawal transaction for the authenticated user")
	public LedgerResponse getWithdraw(
			@AuthenticationPrincipal User user,
			@PathVariable UUID ledgerEntryId) {
		log.info("Listing withdrawals for user: {}", user.getId());
		LedgerEntry ledgerEntry = ledgerEntryService.getWithdrawLedgerById(ledgerEntryId);
		return LedgerMapper.toLedgerResponse(ledgerEntry);
	}
}
