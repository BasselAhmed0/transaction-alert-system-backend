package com.bensystems.transaction_alert_system.util.mapper;

import com.bensystems.transaction_alert_system.model.User;
import com.bensystems.transaction_alert_system.model.Transaction;
import com.bensystems.transaction_alert_system.model.Alert;
import com.bensystems.transaction_alert_system.model.AlertRule;
import com.bensystems.transaction_alert_system.model.AuditLog;
import com.bensystems.transaction_alert_system.dto.UserResponse;
import com.bensystems.transaction_alert_system.dto.TransactionResponse;
import com.bensystems.transaction_alert_system.dto.AlertResponse;
import com.bensystems.transaction_alert_system.dto.AlertRuleResponse;
import com.bensystems.transaction_alert_system.dto.AuditLogResponse;
import com.bensystems.transaction_alert_system.dto.CreateUserRequest;
import com.bensystems.transaction_alert_system.dto.CreateTransactionRequest;
import com.bensystems.transaction_alert_system.dto.CreateAlertRuleRequest;

/**
 * DTO Mapper interface for converting between Entity objects and DTO objects.
 * Uses either ModelMapper library or manual mapping.
 * 
 * TODO - Methods to define in interface:
 * 
 * Entity to DTO (Response):
 * 1. toUserResponse(User entity) → UserResponse
 * 2. toTransactionResponse(Transaction entity) → TransactionResponse
 * 3. toAlertResponse(Alert entity) → AlertResponse
 * 4. toAlertRuleResponse(AlertRule entity) → AlertRuleResponse
 * 5. toAuditLogResponse(AuditLog entity) → AuditLogResponse
 * 
 * DTO to Entity (Request):
 * 6. toUserEntity(CreateUserRequest dto) → User
 * 7. toTransactionEntity(CreateTransactionRequest dto) → Transaction
 * 8. toAlertRuleEntity(CreateAlertRuleRequest dto) → AlertRule
 * 
 * Batch conversions:
 * 9. toUserResponseList(List<User> entities) → List<UserResponse>
 * 10. toTransactionResponseList(List<Transaction> entities) →
 * List<TransactionResponse>
 * 11. toAlertResponseList(List<Alert> entities) → List<AlertResponse>
 */
public interface DTOMapper {

    // Entity -> DTO
    UserResponse toUserResponse(User u);

    TransactionResponse toTransactionResponse(Transaction t);

    AlertResponse toAlertResponse(Alert a);

    AlertRuleResponse toAlertRuleResponse(AlertRule r);

    AuditLogResponse toAuditLogResponse(AuditLog a);

    // DTO -> Entity
    User toUserEntity(CreateUserRequest dto);

    Transaction toTransactionEntity(CreateTransactionRequest dto);

    AlertRule toAlertRuleEntity(CreateAlertRuleRequest dto);

    // Collections
    java.util.List<UserResponse> toUserResponseList(java.util.List<User> list);

    java.util.List<TransactionResponse> toTransactionResponseList(java.util.List<Transaction> list);

    java.util.List<AlertResponse> toAlertResponseList(java.util.List<Alert> list);
}
