# Transaction Alert System - Implementation Guide

## 🎯 What Has Been Done

### ✅ Foundation Layer Complete
- **Entities** (7): User, Transaction, Alert, AlertRule, AuditLog, RefreshToken, TransactionPattern
- **Repositories** (7): All CRUD operations ready
- **Service Interfaces** (9): All major business logic contracts defined
- **DTOs** (40+): Complete input/output objects for all operations

### ✅ Framework Layer Complete
- **Exception Classes** (6): Custom exception types for different scenarios
- **Global Exception Handler**: Centralized error handling (needs implementation)
- **Controllers** (5): REST endpoint skeletons with detailed TODO comments
- **Engine Interfaces** (3): Core business logic contracts

---

## 📝 Next Steps - What You Need to Implement

### Phase 1: Exception Handling
**File**: `exception/GlobalExceptionHandler.java`

**TODO**: 
- Create 8 @ExceptionHandler methods
- Each maps a specific exception to HTTP status
- Use ErrorResponse DTO to structure responses
- Catch 6 custom exceptions + 2 generic ones (validation, general)

**Example Pattern**:
```
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ErrorResponse> handleResourceNotFound(...) {
    // Return 404 with error details
}
```

---

### Phase 2: Exception Constructor Implementation
**Files**: All files in `exception/` folder

**TODO for each exception**:
- Add super() calls to parent RuntimeException
- Create 2 constructors (one with message, one with message + cause)

**Example Pattern**:
```java
public ResourceNotFoundException(String message) {
    super(message);
}

public ResourceNotFoundException(String message, Throwable cause) {
    super(message, cause);
}
```

---

### Phase 3: Controller Endpoint Implementation
**Files**: 
- `controller/AuthController.java` (4 endpoints)
- `controller/TransactionController.java` (8 endpoints)
- `controller/AlertController.java` (7 endpoints)
- `controller/UserController.java` (8 endpoints)
- `controller/ReportController.java` (7 endpoints)

**TODO for each endpoint**:
1. Inject required services into controller
2. Create method with @GetMapping/@PostMapping/@PutMapping annotations
3. Extract DTO from request body or path parameters
4. Call appropriate service method
5. Handle exceptions by throwing custom exceptions
6. Wrap response in ApiResponse using ApiResponseBuilder
7. Return ResponseEntity with appropriate HTTP status

**Key Pattern**:
- Validate input → Call service → Return wrapped response
- If not found → throw ResourceNotFoundException
- If unauthorized → throw UnauthorizedException
- If invalid data → throw BadRequestException

---

### Phase 4: Engine Interface Implementation (Service Impls)
**Files**:
- `service/engine/AlertRuleEngine.java` → `impl/AlertRuleEngineImpl.java`
- `service/engine/RiskScoringEngine.java` → `impl/RiskScoringEngineImpl.java`
- `service/engine/PatternDetectionEngine.java` → `impl/PatternDetectionEngineImpl.java`

**TODO**:
Create implementations for each interface with business logic

---

### Phase 5: Mapper Implementation
**File**: `util/mapper/DTOMapper.java` → implementation

**TODO**:
- Use ModelMapper library OR manual mapping
- Create methods to convert Entity ↔ DTO
- Handle null values and nested objects

---

### Phase 6: Constants and Utilities
**File**: `util/Constants.java`

**TODO**:
- Define all constant values (thresholds, timeouts, messages)
- Add 20+ constants for alert rules, error messages, JWT config

**File**: `util/ApiResponseBuilder.java`

**TODO**:
- Implement 6+ static methods
- Build ApiResponse with generic type
- Handle different HTTP statuses

---

## 🏗️ Architecture Overview

```
Controller (Endpoint)
    ↓ (HTTP Request)
Validation & Security
    ↓
Service Layer (Business Logic)
    ↓
Repository (Database)
    ↓
Entity (Model)
    ↓
Database
```

**Exception Flow**:
```
Service throws custom exception
    ↓
GlobalExceptionHandler catches it
    ↓
Convert to ErrorResponse
    ↓
Return HTTP error response
```

---

## 💡 Implementation Tips

### For Controllers:
1. **Inject services**: Use @Autowired or constructor injection
2. **Validate role**: Use @PreAuthorize("hasRole('ROLE_NAME')")
3. **Extract ID**: Use @PathVariable("id") Long id
4. **Get request body**: Use @RequestBody DTOClass dto
5. **Pagination**: Add page and size parameters
6. **Wrap response**: Return ResponseEntity<ApiResponse<T>>

### For Exceptions:
1. Throw early when validation fails
2. Use descriptive messages
3. Let GlobalExceptionHandler catch them
4. Don't catch in controller (let filter through)

### For Engines:
1. **AlertRuleEngine**: Check each rule condition sequentially
2. **RiskScoringEngine**: Sum all risk factors (0-100 range)
3. **PatternDetectionEngine**: Query repository for historical data

---

## 📊 Service Method Examples to Call

```java
// In Controller
@PostMapping
public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
    @RequestBody CreateTransactionRequest request
) {
    // 1. Call transactionService to create
    Transaction transaction = transactionService.createTransaction(mapToEntity(request));
    
    // 2. Call alertRuleEngine to check rules
    if (alertRuleEngine.evaluateTransaction(transaction)) {
        Alert alert = alertService.createAlert(...);
    }
    
    // 3. Return response
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(apiResponseBuilder.buildSuccessResponse(mapToDTO(transaction)));
}
```

---

## ✨ Testing Your Implementation

After implementing each endpoint:
1. Test with Postman
2. Verify correct HTTP status (200, 201, 400, 404)
3. Check error messages in ErrorResponse
4. Verify JWT authorization works
5. Test role-based access control

---

## 🔗 Integration Points

**When implementing, you'll need to integrate**:
1. **Security**: Spring Security + JWT token validation
2. **Pagination**: PageRequest and Page<T> from Spring Data
3. **Validation**: @Valid and @Validated annotations
4. **Transactions**: @Transactional for service methods
5. **Logging**: Logger for audit trails
6. **Events**: Listen to alert events for notifications

---

## 📋 File Structure Summary

```
exception/
├── ResourceNotFoundException.java
├── BadRequestException.java
├── UnauthorizedException.java
├── ForbiddenException.java
├── UserAlreadyExistsException.java
├── InvalidCredentialsException.java
└── GlobalExceptionHandler.java

controller/
├── AuthController.java
├── TransactionController.java
├── AlertController.java
├── UserController.java
└── ReportController.java

service/
├── engine/
│   ├── AlertRuleEngine.java
│   ├── RiskScoringEngine.java
│   └── PatternDetectionEngine.java
└── impl/ (your implementations go here)

util/
├── Constants.java
├── ApiResponseBuilder.java
└── mapper/
    └── DTOMapper.java
```

---

## 🎓 Learning Path

1. **Start with**: Exception handling (foundation)
2. **Then**: Simple CRUD controllers (GET, POST)
3. **Next**: Complex search/filter endpoints
4. **Finally**: Alert engines and business logic

---

Good luck! Start implementing! 🚀
