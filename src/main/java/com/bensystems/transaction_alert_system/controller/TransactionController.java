package com.bensystems.transaction_alert_system.controller;

import java.net.URI;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;

import com.bensystems.transaction_alert_system.dto.ApiResponse;
import com.bensystems.transaction_alert_system.dto.CreateTransactionRequest;
import com.bensystems.transaction_alert_system.dto.TransactionDTO;
import com.bensystems.transaction_alert_system.dto.TransactionStatsResponse;
import com.bensystems.transaction_alert_system.dto.UpdateTransactionRequest;
import com.bensystems.transaction_alert_system.service.TransactionService;
// Engines handled by service layer

/**
 * Transaction management endpoints for CRUD and advanced search operations.
 *
 * Beginner TODO guidance (clear, step-by-step):
 * - Keep controllers thin: validate inputs and delegate business logic to
 * `TransactionService`.
 * - Use these patterns for endpoints:
 * * List (paginated):
 * 
 * @GetMapping
 *             public ResponseEntity<ApiResponse<Page<TransactionDTO>>>
 *             list(@RequestParam int page, @RequestParam int size) {
 *             Pageable p = PageRequest.of(page, size, Sort.by("id"));
 *             Page<TransactionDTO> results =
 *             transactionService.getAllTransactions(p);
 *             return ResponseEntity.ok(ApiResponse.ok(results, "Transactions
 *             fetched"));
 *             }
 *             * Get by id:
 *             @GetMapping("/{id}")
 *             public ResponseEntity<ApiResponse<TransactionDTO>>
 *             get(@PathVariable Long id) {
 *             var dto = transactionService.getTransactionById(id);
 *             return ResponseEntity.ok(ApiResponse.ok(dto, "Transaction
 *             fetched"));
 *             }
 *             * Create:
 * @PostMapping
 *              public ResponseEntity<ApiResponse<TransactionDTO>>
 *              create(@Valid @RequestBody CreateTransactionRequest req) {
 *              var created = transactionService.createTransaction(req);
 *              URI loc =
 *              ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
 *              return ResponseEntity.created(loc).body(ApiResponse.ok(created,
 *              "Transaction created"));
 *              }
 *              * Update / Delete: use @PutMapping("/{id}")
 *              / @DeleteMapping("/{id}") and protect
 *              them with @PreAuthorize("hasRole('ADMIN')").
 *
 *              - Filters and search: simple query filters should
 *              be @RequestParam; for many
 *              filters create a `TransactionSearchRequest` DTO and accept it
 *              via @RequestBody.
 *              - Security: protect sensitive endpoints with @PreAuthorize and
 *              allow
 *              authenticated access for read operations.
 *              - Responses: always return DTOs wrapped in `ApiResponse` and
 *              appropriate
 *              HTTP status codes (201 for create, 200 for success, 204 for no
 *              content).
 *              - Error handling: throw `ResourceNotFoundException` or
 *              `IllegalArgumentException` from the service and handle
 *              them globally with a `@RestControllerAdvice`.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService transactionService;
    // Engines are used by service layer; removed from controller to keep thin.

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<TransactionDTO>>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        log.debug("Listing transactions page={} size={} sortBy={}", page, size, sortBy);
        Pageable pageable = PageRequest.of(page, Math.max(1, size), Sort.by(sortBy));
        Page<TransactionDTO> pageResult = transactionService.getAllTransactions(pageable);
        return ResponseEntity.ok(ApiResponse.ok(pageResult, "Transactions fetched"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TransactionDTO>> getTransaction(@PathVariable Long id) {
        log.debug("Fetching transaction id={}", id);
        TransactionDTO dto = transactionService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto, "Transaction fetched"));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TransactionDTO>> createTransaction(
            @Valid @RequestBody CreateTransactionRequest transactionRequest) {
        log.info("Create transaction request: type={} amount={}", transactionRequest.transactionType(),
                transactionRequest.amount());
        TransactionDTO createdTransaction = transactionService.createTransaction(transactionRequest);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTransaction.id())
                .toUri();
        return ResponseEntity.created(location).body(ApiResponse.ok(createdTransaction, "Transaction created"));
    }
    // *4. PUT/api/transactions/{id}*-
    // Path param:id*-Input:UpdateTransactionRequest*-Process:

    // Update transaction (status, description)
    // * - Output: ApiResponse<TransactionResponse> with 200 OK
    // * - Security: @PreAuthorize("hasRole('ADMIN')")
    // *
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TransactionDTO>> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTransactionRequest transactionRequest) {
        log.info("Update transaction id={}", id);
        TransactionDTO updatedTransaction = transactionService.updateTransaction(id, transactionRequest);
        return ResponseEntity.ok(ApiResponse.ok(updatedTransaction, "Transaction updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(@PathVariable Long id) {
        log.info("Delete transaction id={}", id);
        boolean deleted = transactionService.deleteTransaction(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> searchTransactions(
            @RequestParam(name = "q", required = false, defaultValue = "") String query) {
        log.debug("Search transactions q='{}'", query);
        List<TransactionDTO> results = transactionService.searchTransactions(query);
        return ResponseEntity.ok(ApiResponse.ok(results, "Search results"));
    }

    @GetMapping("/flagged")
    @PreAuthorize("hasAnyRole('COMPLIANCE_OFFICER','ADMIN')")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getFlaggedTransactions() {
        log.debug("Fetching flagged transactions");
        List<TransactionDTO> flagged = transactionService.getFlaggedTransactions();
        return ResponseEntity.ok(ApiResponse.ok(flagged, "Flagged transactions"));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('AUDITOR','ADMIN')")
    public ResponseEntity<ApiResponse<TransactionStatsResponse>> getStats() {
        log.debug("Fetching transaction statistics");
        List<TransactionDTO> all = transactionService.getAllTransactions();
        List<TransactionDTO> flagged = transactionService.getFlaggedTransactions();
        TransactionStatsResponse stats = new TransactionStatsResponse(all.size(), flagged.size());
        return ResponseEntity.ok(ApiResponse.ok(stats, "Transaction statistics"));
    }
}
