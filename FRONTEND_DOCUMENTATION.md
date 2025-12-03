Title: Angular Front-End Architecture and Implementation Guide for Transaction Alert System

Version: 1.0

Scope
- This document defines the full Angular front-end design that mirrors the backend MVC structure in this project. It covers modules, routing, services, DTO models, forms, state, auth, guards, interceptors, error handling, UI flows, testing, and environment configuration. It is derived from the backend code under src/main/java/com/bensystems/transaction_alert_system and security configuration.

Backend Overview (Source of Truth)
- Controllers
  - /api/auth: AuthController (register, login, refresh, logout)
  - /api/users: UserController (admin CRUD, activate/deactivate, change password)
  - /api/alerts: AlertController (list, get, create, update status, critical, stats)
  - /api/transactions: TransactionController (paged list, get, create, update, delete, search, flagged, stats)
  - /api/reports: ReportController (dashboard summary, export)
- DTOs
  - Common wrapper: ApiResponse<T>
  - Auth: LoginRequest, LoginResponse, RegisterRequest, RegisterResponse, RefreshTokenRequest
  - Users: CreateUserRequest, UpdateUserRequest, ChangePasswordRequest, UserDTO
  - Alerts: AlertDTO, CreateAlertRequest, UpdateAlertStatusRequest
  - Transactions: CreateTransactionRequest, UpdateTransactionRequest, TransactionDTO, TransactionStatsResponse
  - Reports: ReportSummary
  - Rules/Patterns (future admin screens): AlertRuleResponse, CreateAlertRuleRequest, UpdateAlertRuleRequest, TransactionPatternResponse
- Enums
  - Roles: ADMIN, COMPLIANCE_OFFICER, AUDITOR, (plus standard user roles if added)
  - Alerts: AlertSeverity, AlertStatus
  - Transactions: TransactionType, TransactionStatus
  - Rules: RuleType, RulePriority
- Security
  - SecurityConfig uses stateless JWT authentication. Public endpoints: /api/auth/**, /actuator/**. All other endpoints require authentication and/or roles via @PreAuthorize.
  - Expect JWT in Authorization: Bearer <token>. Refresh via /api/auth/refresh.
- Errors
  - GlobalExceptionHandler exists. ApiResponse typically wraps success data. Validation exceptions produce structured error responses.

Angular Application Architecture
- High-level principles
  - Mirror backend domains: auth, users, alerts, transactions, reports, rules (future), patterns (future).
  - Thin components, heavy services. Components present data and bind forms. Services call HTTP API and map ApiResponse<T> to domain models.
  - Central interceptors for JWT, error handling, and auth refresh.
  - Guards protect routes by roles.
  - Shared module for common UI and utilities.
  - Core module for singleton services (AuthService, TokenService, Http interceptors).

Folder Structure
- src/app/
  - core/
    - interceptors/
      - auth.interceptor.ts
      - error.interceptor.ts
    - services/
      - auth.service.ts
      - token.service.ts
      - api-base.service.ts
    - guards/
      - auth.guard.ts
      - role.guard.ts
    - core.module.ts
  - shared/
    - components/
      - toolbar/
      - sidenav/
      - paginator/
    - pipes/
    - directives/
    - models/ (global/common models)
    - shared.module.ts
  - features/
    - auth/
      - pages/
        - login-page/
        - register-page/
      - auth.module.ts
    - users/
      - pages/
        - users-list/
        - user-detail/
        - user-edit/
      - services/
        - users.service.ts
      - models/
        - user.model.ts
      - users.module.ts
    - alerts/
      - pages/
        - alerts-list/
        - alert-detail/
        - alert-create/
      - services/
        - alerts.service.ts
      - models/
        - alert.model.ts
      - alerts.module.ts
    - transactions/
      - pages/
        - transactions-list/
        - transaction-detail/
        - transaction-create/
        - transaction-edit/
      - services/
        - transactions.service.ts
      - models/
        - transaction.model.ts
      - transactions.module.ts
    - reports/
      - pages/
        - dashboard/
      - services/
        - reports.service.ts
      - models/
        - report.model.ts
      - reports.module.ts
    - admin/
      - rules/ (future)
      - patterns/ (future)
  - app-routing.module.ts
  - app.component.*
  - app.module.ts

TypeScript Models (DTO Mirrors)
- ApiResponse<T>
  interface ApiResponse<T> { success?: boolean; message?: string; data?: T; errors?: any; }
- Auth
  interface LoginRequest { username: string; password: string; }
  interface LoginResponse { accessToken: string; refreshToken: string; tokenType?: string; expiresIn?: number; }
  interface RegisterRequest { username: string; email: string; password: string; fullName?: string; }
  interface RegisterResponse { id?: number; username: string; email: string; message?: string; }
  interface RefreshTokenRequest { refreshToken: string; }
- Users
  interface UserDTO { id: number; username: string; email: string; fullName?: string; roles?: string[]; active?: boolean; createdAt?: string; }
  interface CreateUserRequest { username: string; email: string; password: string; fullName?: string; roles?: string[]; }
  interface UpdateUserRequest { email?: string; fullName?: string; roles?: string[]; active?: boolean; }
  interface ChangePasswordRequest { oldPassword: string; newPassword: string; }
- Alerts
  type AlertSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  type AlertStatus = 'OPEN' | 'INVESTIGATING' | 'RESOLVED' | 'DISMISSED';
  interface AlertDTO { id: number; description: string; severity: AlertSeverity; status: AlertStatus; transactionId: number; }
  interface CreateAlertRequest { transactionId: number; description: string; }
  interface UpdateAlertStatusRequest { status: AlertStatus; notes?: string; }
- Transactions
  type TransactionType = 'DEPOSIT' | 'WITHDRAWAL' | 'TRANSFER' | 'PAYMENT' | 'REFUND' | 'OTHER';
  type TransactionStatus = 'PENDING' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
  interface TransactionDTO { id: number; amount: string; transactionType: TransactionType; status: TransactionStatus; isFlagged: boolean; }
  interface CreateTransactionRequest { transactionType: TransactionType; amount: string; senderAccount?: string; receiverAccount?: string; senderName?: string; receiverName?: string; description?: string; transactionDate?: string; currency?: string; referenceNumber?: string; countryCode?: string; }
  interface UpdateTransactionRequest { amount?: string; description?: string; status?: TransactionStatus; isFlagged?: boolean; }
- Reports
  interface ReportSummary { totalUsers: number; totalTransactions: number; totalAlerts: number; startDate?: string; endDate?: string; }
- Stats
  interface TransactionStatsResponse { totalCount: number; flaggedCount: number; }

HTTP Endpoints Mapped to Services
- Base URL: configurable via environment.ts, e.g., http://localhost:8080
- All responses use ApiResponse<T> unless noted.

AuthService
- POST /api/auth/register -> ApiResponse<RegisterResponse>
- POST /api/auth/login -> ApiResponse<LoginResponse>
- POST /api/auth/refresh -> ApiResponse<LoginResponse> (input: RefreshTokenRequest)
- POST /api/auth/logout -> ApiResponse<void> (include Refresh-Token header when available)

UsersService (ADMIN only)
- GET /api/users -> ApiResponse<UserDTO[]>
- GET /api/users/{id} -> ApiResponse<UserDTO>
- POST /api/users -> ApiResponse<UserDTO> (CreateUserRequest)
- PUT /api/users/{id} -> ApiResponse<UserDTO> (UpdateUserRequest)
- DELETE /api/users/{id} -> 204 No Content
- PUT /api/users/{id}/activate -> ApiResponse<UserDTO>
- PUT /api/users/{id}/deactivate -> ApiResponse<UserDTO>
- PUT /api/users/{id}/password -> ApiResponse<void> (ChangePasswordRequest)

AlertsService
- GET /api/alerts?severity=...&status=... -> ApiResponse<AlertDTO[]>
- GET /api/alerts/{id} -> ApiResponse<AlertDTO>
- POST /api/alerts -> ApiResponse<AlertDTO> (CreateAlertRequest)
- PUT /api/alerts/{id}/status -> ApiResponse<AlertDTO> (UpdateAlertStatusRequest)
- GET /api/alerts/critical -> ApiResponse<AlertDTO[]>
- GET /api/alerts/stats -> ApiResponse<{ activeAlerts: number }>

TransactionsService
- GET /api/transactions?page=&size=&sortBy= -> ApiResponse<Page<TransactionDTO>>
  - Page<T> structure: Use PageResponse<T> if the backend wraps. If not, Spring page JSON has fields: content, totalElements, totalPages, size, number, sort, first, last.
- GET /api/transactions/{id} -> ApiResponse<TransactionDTO>
- POST /api/transactions -> ApiResponse<TransactionDTO> (CreateTransactionRequest)
- PUT /api/transactions/{id} -> ApiResponse<TransactionDTO> (UpdateTransactionRequest; ADMIN only)
- DELETE /api/transactions/{id} -> 204 No Content (ADMIN only)
- GET /api/transactions/search?q= -> ApiResponse<TransactionDTO[]>
- GET /api/transactions/flagged -> ApiResponse<TransactionDTO[]>
- GET /api/transactions/stats -> ApiResponse<TransactionStatsResponse>

ReportsService
- GET /api/reports/dashboard?dateFrom=&dateTo= -> ApiResponse<{ summary: ReportSummary, criticalAlerts: number }>
- GET /api/reports/export?format=pdf|excel -> binary (Content-Disposition attachment)

Angular Modules and Routing
- app-routing.module.ts
  - '' -> redirect to '/dashboard' (AuthGuard)
  - '/login' -> AuthModule/LoginPage (NoAuthGuard optional)
  - '/register' -> AuthModule/RegisterPage (optional)
  - '/dashboard' -> ReportsModule/DashboardPage (AuthGuard)
  - '/transactions' -> TransactionsModule (AuthGuard)
  - '/alerts' -> AlertsModule (AuthGuard, RoleGuard for COMPLIANCE_OFFICER or ADMIN on some routes)
  - '/users' -> UsersModule (RoleGuard: ADMIN)
  - '/admin' -> AdminModule (RoleGuard: ADMIN) [future]

Guards and Roles
- AuthGuard: checks presence/validity of JWT via TokenService. Redirect to /login.
- RoleGuard: validates user roles embedded in JWT or fetched via user profile endpoint (if available). Block and redirect with message.

Interceptors
- auth.interceptor.ts
  - Attaches Authorization: Bearer <accessToken> if available and request is to API base URL.
  - On 401, attempts one-time refresh using refresh token via AuthService.refresh(). Retries original request on success.
- error.interceptor.ts
  - Converts ApiResponse error payloads and HttpErrorResponse into user-friendly errors.
  - Optionally logs via a LoggingService and shows notifications (MatSnackBar/Toastr).

Auth Flow
- LoginPage submits LoginRequest to AuthService.login -> stores tokens in TokenService (localStorage) with expiry metadata.
- TokenService provides getAccessToken(), getRefreshToken(), isExpired() helpers.
- On token expiry, interceptor calls AuthService.refresh; if fails, logout and redirect to /login.
- Logout calls /api/auth/logout with Refresh-Token header when available, clears tokens.

Components and Views
- Auth
  - LoginPage: ReactiveForm with username/password. On submit, call login, redirect to dashboard.
  - RegisterPage: ADMIN flow or public registration depending on product; call register and report status.
- Dashboard (Reports)
  - Loads /api/reports/dashboard. Widgets show: totalUsers, totalTransactions, totalAlerts, criticalAlerts, date range picker.
- Transactions
  - TransactionsList: MatTable with pagination, sorting, search box (/search endpoint), filter chips for status/type.
  - TransactionDetail: shows TransactionDTO; action buttons for Admin (Edit/Delete) and flags.
  - TransactionCreate/Edit: ReactiveForm bound to CreateTransactionRequest/UpdateTransactionRequest with validation.
- Alerts
  - AlertsList: filter by severity/status via query params; list cards/table; badge colors by severity.
  - AlertDetail: show description, transaction link, status; form control to update status and notes.
  - AlertCreate: simple form for transactionId + description.
- Users (Admin)
  - UsersList: table with activate/deactivate actions.
  - UserDetail: profile data and roles.
  - UserEdit/Create: forms for admin to manage users and reset passwords.

Reactive Forms: Structures and Validators
- LoginForm
  - username: [required]
  - password: [required]
- RegisterForm
  - username: [required, minLength(3)]
  - email: [required, email]
  - password: [required, minLength(8)]
  - fullName: [optional]
- CreateTransactionForm
  - transactionType: [required]
  - amount: [required, pattern for decimal, > 0]
  - senderAccount, receiverAccount: [optional, maxLength(34)]
  - description: [optional, maxLength(512)]
  - transactionDate: [optional]
  - currency: [optional, length 3]
  - referenceNumber: [optional]
  - countryCode: [optional, length 2]
- UpdateTransactionForm
  - amount: [optional, > 0]
  - status: [optional]
  - isFlagged: [optional]
- CreateAlertForm
  - transactionId: [required]
  - description: [required, minLength(3)]
- UpdateAlertStatusForm
  - status: [required]
  - notes: [optional]
- CreateUserForm
  - username: [required]
  - email: [required, email]
  - password: [required]
  - roles: [optional]
- UpdateUserForm
  - email: [optional, email]
  - fullName: [optional]
  - roles: [optional]

State Management Strategy
- Start with service-with-store pattern using RxJS BehaviorSubjects inside services (e.g., currentUser$, alerts$, transactions$).
- For complex flows or cross-feature state, introduce NgRx gradually (auth, entities, router-store) with strict typing matching DTOs.

HTTP Client Details
- All requests/response bodies are JSON except /api/reports/export which returns binary. Use { responseType: 'blob' } for export.
- Spring Page JSON mapping example:
  interface Page<T> { content: T[]; totalElements: number; totalPages: number; size: number; number: number; first: boolean; last: boolean; }

Error Handling
- Expect validation errors with ValidationErrorResponse, ErrorResponse. Map these to form errors.
- Global HTTP error interceptor should:
  - 400: show validation messages; set form control errors when possible
  - 401: delegate to refresh flow or redirect login
  - 403: show insufficient permissions; optionally route to /dashboard
  - 404: show not found; route back to list
  - 500: generic error toast and optional bug report link

Role-Based UI Controls
- Use a hasRole directive or pipe that checks roles from decoded JWT.
- Hide admin-only buttons (edit/delete) for non-admins.
- Protect routes with RoleGuard; additionally, back-end @PreAuthorize still enforces security.

Token and Session Management
- TokenService stores tokens and their expiries in localStorage. Structure example:
  {
    accessToken: string,
    accessTokenExpiresAt: number,
    refreshToken: string,
    refreshTokenExpiresAt: number,
    user?: { id, username, roles }
  }
- Decode JWT to extract roles (e.g., claim roles or authorities). If backend uses a different claim, update accordingly.

Environment Configuration
- src/environments/environment.ts
  export const environment = { production: false, apiBaseUrl: 'http://localhost:8080' };
- src/environments/environment.prod.ts
  export const environment = { production: true, apiBaseUrl: 'https://your-domain' };

Security/CORS
- Ensure backend allows CORS from http://localhost:4200. If not configured yet, add CorsConfiguration (allowedOrigins, allowedHeaders, allowedMethods) in SecurityConfig.

Testing Strategy
- Unit tests (Jasmine/Karma)
  - Services: use HttpClientTestingModule and HttpTestingController
  - Interceptors: test token injection and refresh flow by simulating 401
  - Guards: test with mocked TokenService and Router
  - Components: shallow tests focusing on template bindings and interactions
- Example service test snippet
  - it('login calls /api/auth/login and stores tokens', () => { ... })
- E2E tests
  - Use Cypress or Playwright: login flow, navigate to dashboard, list transactions, create alert.

Sample Angular Service Signatures
- api-base.service.ts
  - protected get<T>(url: string, params?): Observable<T>
  - protected post<T>(url: string, body, options?): Observable<T>
  - protected put<T>(url: string, body): Observable<T>
  - protected delete<T>(url: string): Observable<T>
- auth.service.ts
  - login(req: LoginRequest): Observable<LoginResponse>
  - register(req: RegisterRequest): Observable<RegisterResponse>
  - refresh(req: RefreshTokenRequest): Observable<LoginResponse>
  - logout(): Observable<void>
  - currentUser$ BehaviorSubject<UserDTO | null>
- users.service.ts (ADMIN)
  - list(): Observable<UserDTO[]>
  - get(id: number): Observable<UserDTO>
  - create(req: CreateUserRequest): Observable<UserDTO>
  - update(id: number, req: UpdateUserRequest): Observable<UserDTO>
  - remove(id: number): Observable<void>
  - activate(id: number): Observable<UserDTO>
  - deactivate(id: number): Observable<UserDTO>
  - changePassword(id: number, req: ChangePasswordRequest): Observable<void>
- alerts.service.ts
  - list(filters?: { severity?: AlertSeverity; status?: AlertStatus }): Observable<AlertDTO[]>
  - get(id: number): Observable<AlertDTO>
  - create(req: CreateAlertRequest): Observable<AlertDTO>
  - updateStatus(id: number, req: UpdateAlertStatusRequest): Observable<AlertDTO>
  - critical(): Observable<AlertDTO[]>
  - stats(): Observable<{ activeAlerts: number }>
- transactions.service.ts
  - page(params: { page?: number; size?: number; sortBy?: string }): Observable<Page<TransactionDTO>>
  - get(id: number): Observable<TransactionDTO>
  - create(req: CreateTransactionRequest): Observable<TransactionDTO>
  - update(id: number, req: UpdateTransactionRequest): Observable<TransactionDTO>
  - remove(id: number): Observable<void>
  - search(q: string): Observable<TransactionDTO[]>
  - flagged(): Observable<TransactionDTO[]>
  - stats(): Observable<TransactionStatsResponse>
- reports.service.ts
  - dashboard(params?: { dateFrom?: string; dateTo?: string }): Observable<{ summary: ReportSummary; criticalAlerts: number }>
  - export(format: 'pdf' | 'excel'): Observable<Blob>

API Response Mapping Helpers
- Many endpoints return ApiResponse<T>. In services map ApiResponse<T>.data to T. Create an RxJS operator:
  - mapApi = <T>() => map((r: ApiResponse<T>) => r.data as T)

Router Guards Implementation Notes
- RoleGuard reads required roles from route data: data: { roles: ['ADMIN'] }
- Check decoded JWT roles or currentUser$. If missing role, navigate to '/dashboard' and notify.

UI/UX Conventions
- Use Angular Material for consistency: MatToolbar, MatSidenav, MatTable, MatPaginator, MatFormField, MatInput, MatSelect, MatButton, MatSnackBar.
- Breadcrumbs per feature.
- Loading indicators on API calls; disable submit buttons while pending.
- Confirm dialogs for destructive actions (delete, deactivate).

Internationalization (Optional)
- Plan i18n with Angular i18n or ngx-translate. Wrap strings in translation pipe.

Accessibility
- Use ARIA roles and labels for tables, buttons, and forms. Ensure color contrast for alert severity chips.

Performance
- Lazy-load feature modules.
- Use OnPush change detection for presentational components.
- TrackBy functions in lists.

Security Considerations
- Never store tokens in cookies with lax settings; prefer localStorage for SPA with XSS hardening, or secure HttpOnly cookies if using backend session.
- Sanitize user inputs and dangerouslySetHTML-like bindings.
- Logout on refresh failure; handle clock skew in expiry calculations.

Build and Deploy
- Angular CLI standard build
  - ng build --configuration production
- Configure API base URL via environment.prod.ts
- Handle reverse proxy/CORS in production (Nginx, Spring CORS config)

Backend-Frontend DTO Parity Checklist
- Compare these key DTOs and enums during integration:
  - AlertDTO matches id, description, severity, status, transactionId
  - TransactionDTO matches id, amount (as string/BigDecimal), transactionType, status, isFlagged
  - CreateTransactionRequest fields supported by form and validated client-side
  - UpdateTransactionRequest supports admin edits only
  - Auth tokens structure matches LoginResponse fields used by front-end
  - UserDTO fields surfaced by admin screens (id, username, email, roles, active)
  - ReportSummary fields present in dashboard

Open Items / Assumptions
- JwtAuthenticationFilter and CustomUserDetailsService exist and supply roles inside JWT. If roles claim differs, adjust RoleGuard.
- CORS configuration may need enabling for http://localhost:4200.
- Some DTOs exist but are not wired via controllers yet (AlertRule*, TransactionPattern*). Admin screens planned for future.
- PageResponse<T> exists in DTOs but controllers currently return Page<T> wrapped in ApiResponse. Validate actual runtime JSON shape and adjust TS Page interface accordingly.

Reference: Endpoint Matrix by Role
- Anonymous
  - POST /api/auth/register, /api/auth/login, /api/auth/refresh
- Authenticated
  - GET/POST Transactions basic flows
  - GET Alerts basic flows
  - Dashboard
- COMPLIANCE_OFFICER
  - Alerts: list, detail, create, update status, critical
- AUDITOR
  - Reports: dashboard, transaction stats
- ADMIN
  - Users CRUD and status changes
  - Transactions update/delete
  - Alerts all + stats

Appendix: Example Angular Code Sketches (abbreviated)
- auth.interceptor.ts
  - Add bearer token; on 401 try refresh; if still 401 -> logout
- error.interceptor.ts
  - Map ApiResponse.error or HttpErrorResponse to notifications
- role.guard.ts
  - CanActivate: decode JWT and check roles
- transactions.service.ts
  - page(params) { return this.http.get<ApiResponse<Page<TransactionDTO>>>(`${api}/transactions`, { params }).pipe(mapApi<Page<TransactionDTO>>() ); }

Completion Criteria
- With this guide, a front-end dev can scaffold the Angular app, generate feature modules, implement services against the defined endpoints, wire guards and interceptors, and produce the required pages with reactive forms and role-based access that mirror the backend MVC structure.
