# Service Layer Implementation Quick Reference

## DTO-First Architecture Summary

All services now follow a **DTO-first, entity-internal** pattern:

```
Controller (receives DTOs)
    ↓
Service Interface (accepts/returns DTOs, DTOs, no entities exposed)
    ↓
Service Implementation (validates, maps to entities, calls repositories, maps back to DTOs)
    ↓
Repository (works with entities)
    ↓
Database
```

---

## Generic Service Pattern Template

Every service method should follow this pattern:

```java
@Override
public XDTO createX(CreateXRequest request) {
    // 1. VALIDATE input
    if (request.field() == null || request.field().isBlank()) {
        throw new BadRequestException("Field is required");
    }
    
    // 2. CHECK for duplicates/conflicts
    if (repository.existsByField(request.field())) {
        throw new UserAlreadyExistsException("Already exists");
    }
    
    // 3. MAP request to entity
    X entity = modelMapper.map(request, X.class);
    
    // 4. PROCESS business logic
    // - Set defaults
    // - Apply transformations
    // - Call other services (scoring, rules, etc.)
    entity.setField(value);
    
    // 5. PERSIST to database
    X saved = repository.save(entity);
    
    // 6. MAP entity back to DTO
    return modelMapper.map(saved, XDTO.class);
}
```

---

## Service Checklist for Implementation

For each service method, ensure:

- [ ] **Input Validation**: Check all request fields; throw `BadRequestException` if invalid
- [ ] **Existence Checks**: Fetch from DB; throw `ResourceNotFoundException` (or specific exception) if missing
- [ ] **Duplicate Prevention**: Check for conflicts; throw `UserAlreadyExistsException` if duplicate
- [ ] **DTO Mapping**: Map request/entity to DTO using ModelMapper
- [ ] **Business Logic**: Apply domain rules, call engines, update state
- [ ] **Persistence**: Save to repository
- [ ] **Response Mapping**: Convert saved entity to DTO before returning
- [ ] **Exception Handling**: Throw appropriate custom exceptions (never return null for errors)
- [ ] **Audit Logging**: Log sensitive operations (create/update/delete users, login, etc.)
- [ ] **Return Type**: Always return XDTO or List<XDTO>, never entities

---

## Exception Usage by Scenario

| Scenario | Exception | HTTP Status |
|----------|-----------|------------|
| User not found | `UserNotFoundException` | 404 |
| Transaction not found | `TransactionNotFoundException` | 404 |
| Email already registered | `UserAlreadyExistsException` | 409 |
| Invalid password | `InvalidCredentialsException` | 401 |
| User not authenticated | `UnauthorizedException` | 401 |
| User lacks permission | `ForbiddenException` | 403 |
| Invalid request data | `BadRequestException` | 400 |
| Invalid user data | `InvalidUserDataException` | 400 |
| Unexpected error | `Exception` (caught by global handler) | 500 |

---

## Common Service Implementations

### Finding & Validating by ID

```java
@Override
public XDTO getXById(Long id) {
    X entity = repository.findById(id)
        .orElseThrow(() -> new XNotFoundException("X with id " + id + " not found"));
    return modelMapper.map(entity, XDTO.class);
}
```

### Listing All with Mapping

```java
@Override
public List<XDTO> getAllX() {
    List<X> entities = repository.findAll();
    return entities.stream()
        .map(entity -> modelMapper.map(entity, XDTO.class))
        .toList();
}
```

### Updating an Entity

```java
@Override
public XDTO updateX(Long id, UpdateXRequest request) {
    X entity = repository.findById(id)
        .orElseThrow(() -> new XNotFoundException("X not found"));
    
    // Validate changes
    if (request.email() != null && !request.email().equals(entity.getEmail())) {
        if (repository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already in use");
        }
    }
    
    // Apply updates
    entity.setField(request.field());
    // ... more mappings
    
    X updated = repository.save(entity);
    return modelMapper.map(updated, XDTO.class);
}
```

### Soft Delete

```java
@Override
public boolean deleteX(Long id) {
    X entity = repository.findById(id)
        .orElseThrow(() -> new XNotFoundException("X not found"));
    
    entity.setIsActive(false);
    entity.setDeletedAt(LocalDateTime.now());
    repository.save(entity);
    
    return true;
}
```

---

## Constructor Injection Pattern

All services use constructor injection:

```java
@Service
public class XServiceImpl implements XService {
    private final XRepository xRepository;
    private final ModelMapper modelMapper;
    private final OtherService otherService;
    
    public XServiceImpl(XRepository xRepository, ModelMapper modelMapper, OtherService otherService) {
        this.xRepository = xRepository;
        this.modelMapper = modelMapper;
        this.otherService = otherService;
    }
    
    // methods...
}
```

**Benefits:**
- Immutable dependencies (final fields)
- Easy testing with mock injection
- Clear dependency visibility
- No circular dependency issues

---

## ModelMapper Usage

### Basic Mapping

```java
// Map entity to DTO
UserDTO dto = modelMapper.map(user, UserDTO.class);

// Map request to entity
User user = modelMapper.map(createUserRequest, User.class);
```

### Collections

```java
// Map list of entities to list of DTOs
List<UserDTO> dtos = users.stream()
    .map(user -> modelMapper.map(user, UserDTO.class))
    .toList();
```

### Custom Mapping (if needed)

Register in `ModelMapperConfig`:

```java
modelMapper.typeMap(Transaction.class, TransactionDTO.class)
    .addMapping(src -> src.getAccount().getNumber(), TransactionDTO::setAccountNumber)
    .addMapping(Transaction::getCreatedAt, TransactionDTO::setTimestamp);
```

---

## Service Test Template

```java
@Test
void testCreateX_Success() {
    CreateXRequest request = new CreateXRequest(...);
    
    XDTO result = service.createX(request);
    
    assertNotNull(result);
    assertEquals(request.field(), result.field());
    // Verify saved to repository
    verify(repository).save(any(X.class));
}

@Test
void testCreateX_InvalidInput_ThrowsBadRequest() {
    CreateXRequest request = new CreateXRequest(null, "invalid");
    
    assertThrows(BadRequestException.class, () -> service.createX(request));
    // Verify NOT saved to repository
    verify(repository, never()).save(any());
}

@Test
void testGetXById_NotFound_ThrowsException() {
    when(repository.findById(99L)).thenReturn(Optional.empty());
    
    assertThrows(XNotFoundException.class, () -> service.getXById(99L));
}
```

---

## Related Files

- **Interfaces**: `src/main/java/com/bensystems/transaction_alert_system/service/*.java`
- **Implementations**: `src/main/java/com/bensystems/transaction_alert_system/service/impl/*ServiceImpl.java`
- **DTOs**: `src/main/java/com/bensystems/transaction_alert_system/dto/*.java`
- **Exceptions**: `src/main/java/com/bensystems/transaction_alert_system/exception/*.java`
- **Exception Handler**: `src/main/java/com/bensystems/transaction_alert_system/exception/GlobalExceptionHandler.java`
- **ModelMapper Config**: `src/main/java/com/bensystems/transaction_alert_system/config/ModelMapperConfig.java`

---

## Implementation Order Recommendation

1. **Complete UserService** (already partially done)
   - Implement remaining 14 methods
   - Add password validation logic
   - Test all user management flows

2. **Complete AuthService**
   - Integrate with UserService
   - Implement JWT token generation (use JwtTokenProvider)
   - Add RefreshTokenService calls

3. **Complete TransactionService**
   - Integrate with AlertRuleEngine
   - Integrate with RiskScoringEngine
   - Implement scoring and flagging logic

4. **Complete AlertService**
   - Integrate with TransactionService
   - Add severity calculation
   - Implement alert assignment

5. **Complete AlertRuleService**
   - Integrate with AlertRuleEngine
   - Implement rule evaluation
   - Add rule caching/refresh

6. **Complete supporting services** (ReportService, AuditLogService, etc.)

---

**Generated:** November 15, 2025
**For:** Service Layer Implementation Phase
