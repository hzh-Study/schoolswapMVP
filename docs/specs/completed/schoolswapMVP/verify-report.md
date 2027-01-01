---
feature: schoolswapMVP
spec_receipt_sha256: 5bc53fbe24280de77bd0374f531d7c27534f9f2a24dc54515d72b13e152e4352
tasks_receipt_sha256: 1d1b188c4dea4c9b2b78376a6f7e650eaf7f1563ceb67e585e49e79631180578
review_fixed_point: 4b825dc642cb6eb9a060e54bf8d69288fbee4904
review_head: 4b825dc642cb6eb9a060e54bf8d69288fbee4904
review_scope_sha256: 9670cba30376f3b8426d19175c6a41347bb097fa783cf00f84560be024ef37d8
review_mode: parallel_subagents
standards_verdict: APPROVE
spec_verdict: APPROVE
must_fix_rounds: 2
stage_trace:
  propose: completed
  apply: completed
  archive: completed
---

# schoolswapMVP · Evidence

## AC → Task → Result

| AC | Task | Result | Evidence |
|---|---|---|---|
| AC-01 | T-01 | PASS | `AuthApiTest` covers registration, login/session, profile, logout, and disabled-account access. |
| AC-02 | T-01, T-02 | PASS | `AuthApiTest.onlyAdminCanDisableAnAccountAndDisabledUsersLoseAccess` and `ListingApiTest.onlyTheOwnerOrAdminCanTakeDownAListing`. |
| AC-03 | T-02 | PASS | `ListingApiTest` publish, image, owner maintenance, idempotency replay and concurrent replay; MySQL browser run. |
| AC-04 | T-02 | PASS | `ListingApiTest` keyword/category/price and pagination; browser search. |
| AC-05 | T-03 | PASS | `OrderApiTest` reservation race, same-key replay, concurrent replay and participant contact boundary. |
| AC-06 | T-03 | PASS | `OrderApiTest.buyerAndSellerCanFollowOrderStatesAndOnlyTheyCanSeeContactDetails`; MySQL browser complete/cancel. |
| AC-07 | T-04 | PASS | `docs/thesis/需求分析.md`, `docs/thesis/数据库设计.md`, `docs/thesis/系统测试.md`. |
| AC-08 | T-04 | PASS | 14 H2 API tests, Vite production build, MySQL-backed browser smoke and Harness checks. |

## TDD Evidence

| Task | AC | Test | Test File | RED | GREEN |
|---|---|---|---|---|---|
| T-01 | AC-01 | `registersAStudentAndDoesNotExposePassword` | `backend/src/test/java/edu/campus/schoolswap/auth/AuthApiTest.java` | Registration route returned 404 before implementation. | Registration returned 201 and password was absent from the response. |
| T-02 | AC-03 | `loggedInStudentCanPublishAListing` | `backend/src/test/java/edu/campus/schoolswap/listing/ListingApiTest.java` | Listing publish route returned 404 before implementation. | Publish returned 201 with listing fields and image list. |

## Verification

| Command | Exit Code | Result | Evidence |
|---|---|---|---|
| `mvn -q test` (from `backend`) | 0 | PASS | Surefire: Auth 5/5, Listing 4/4, Order 5/5; 14 total, 0 failures/errors/skips. |
| `npm run build` (from `frontend`) | 0 | PASS | Vite production bundle built successfully. |
| `npm run test:browser` (from `frontend`, local MySQL profile) | 0 | PASS | Registration, listing publish/search, order complete/cancel, admin disable/restore. MySQL queries confirmed completed and cancelled order states; generated demo rows were cleaned afterward. |
| `python docs/harness/linters/invariant-check.py` | 0 | PASS | No confirmed invariant rules; no checks to run. |
| `python docs/harness/linters/spec-sync-check.py` | 0 | PASS | Feature task/spec synchronization check completed. |
| `git diff --check` | 0 | PASS | No whitespace errors. |

Review-driven fixes for order/listing idempotency, pagination and request validation were verified by the full API suite and targeted concurrent retry assertions; no RED/GREEN evidence is claimed for these fixes.

## Review

Fixed point: `4b825dc642cb6eb9a060e54bf8d69288fbee4904` (empty tree)

Review HEAD: `4b825dc642cb6eb9a060e54bf8d69288fbee4904` (empty tree)

Review scope: `9670cba30376f3b8426d19175c6a41347bb097fa783cf00f84560be024ef37d8`

Reviewed paths: `README.md, backend/pom.xml, backend/src/main/java/edu/campus/schoolswap/SchoolSwapApplication.java, backend/src/main/java/edu/campus/schoolswap/auth/AdminBootstrap.java, backend/src/main/java/edu/campus/schoolswap/auth/AdminUserController.java, backend/src/main/java/edu/campus/schoolswap/auth/AdminUserService.java, backend/src/main/java/edu/campus/schoolswap/auth/AdminUserView.java, backend/src/main/java/edu/campus/schoolswap/auth/AuthController.java, backend/src/main/java/edu/campus/schoolswap/auth/AuthService.java, backend/src/main/java/edu/campus/schoolswap/auth/LoginRequest.java, backend/src/main/java/edu/campus/schoolswap/auth/RegisterRequest.java, backend/src/main/java/edu/campus/schoolswap/auth/SetAccountStatusRequest.java, backend/src/main/java/edu/campus/schoolswap/auth/UpdateProfileRequest.java, backend/src/main/java/edu/campus/schoolswap/auth/UserAccount.java, backend/src/main/java/edu/campus/schoolswap/auth/UserMapper.java, backend/src/main/java/edu/campus/schoolswap/auth/UserProfile.java, backend/src/main/java/edu/campus/schoolswap/common/ApiError.java, backend/src/main/java/edu/campus/schoolswap/common/ApiException.java, backend/src/main/java/edu/campus/schoolswap/common/ApiExceptionHandler.java, backend/src/main/java/edu/campus/schoolswap/common/PageResult.java, backend/src/main/java/edu/campus/schoolswap/common/PaginationConfiguration.java, backend/src/main/java/edu/campus/schoolswap/listing/AdminListingController.java, backend/src/main/java/edu/campus/schoolswap/listing/CreateListingRequest.java, backend/src/main/java/edu/campus/schoolswap/listing/ImageStorageService.java, backend/src/main/java/edu/campus/schoolswap/listing/ListingController.java, backend/src/main/java/edu/campus/schoolswap/listing/ListingSearchRequest.java, backend/src/main/java/edu/campus/schoolswap/listing/ListingView.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductCategory.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductCondition.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductImageMapper.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductImageRow.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductMapper.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductRow.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductService.java, backend/src/main/java/edu/campus/schoolswap/listing/ProductStatus.java, backend/src/main/java/edu/campus/schoolswap/listing/UpdateListingRequest.java, backend/src/main/java/edu/campus/schoolswap/listing/UploadResourceConfiguration.java, backend/src/main/java/edu/campus/schoolswap/orders/CancelOrderRequest.java, backend/src/main/java/edu/campus/schoolswap/orders/CreateOrderRequest.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderController.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderMapper.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderRow.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderService.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderStatus.java, backend/src/main/java/edu/campus/schoolswap/orders/OrderView.java, backend/src/main/resources/application-local.yml, backend/src/main/resources/application-test.yml, backend/src/main/resources/application.yml, backend/src/main/resources/db/schema-h2.sql, backend/src/main/resources/db/schema.sql, backend/src/main/resources/mapper/OrderMapper.xml, backend/src/main/resources/mapper/ProductImageMapper.xml, backend/src/main/resources/mapper/ProductMapper.xml, backend/src/main/resources/mapper/UserMapper.xml, backend/src/test/java/edu/campus/schoolswap/auth/AuthApiTest.java, backend/src/test/java/edu/campus/schoolswap/listing/ListingApiTest.java, backend/src/test/java/edu/campus/schoolswap/orders/OrderApiTest.java, backend/src/test/resources/application-test.yml, backend/src/test/resources/db/schema-test.sql, docs/thesis/数据库设计.md, docs/thesis/系统测试.md, docs/thesis/需求分析.md, frontend/.gitignore, frontend/.vscode/extensions.json, frontend/README.md, frontend/index.html, frontend/package-lock.json, frontend/package.json, frontend/public/favicon.svg, frontend/public/icons.svg, frontend/scripts/browser-smoke.mjs, frontend/src/App.vue, frontend/src/assets/hero.png, frontend/src/assets/vite.svg, frontend/src/assets/vue.svg, frontend/src/components/HelloWorld.vue, frontend/src/main.js, frontend/src/order.css, frontend/src/style.css, frontend/vite.config.js, scripts/start-local-mysql.ps1`

Excluded pre-existing paths: `.codex/hooks.json, .gitignore, AGENTS.md, docs/.helixharness-init-state.json, docs/harness/index.md, docs/harness/infrastructure/api.md, docs/harness/infrastructure/concurrency.md, docs/harness/infrastructure/database.md, docs/harness/infrastructure/index.md, docs/harness/infrastructure/logging.md, docs/harness/infrastructure/security.md, docs/harness/invariants/biz.md, docs/harness/linters/index.md, docs/harness/linters/invariant-check.py, docs/harness/linters/spec-sync-check.py, docs/hooks/cr-checklist.md, docs/hooks/index.md, docs/hooks/post-action.md, docs/knowledge/index.md, docs/knowledge/project-context.md`

### Standards

Verdict: `APPROVE`

Independent Standards review returned 0 findings. The current-read replay handling, bounded PageHelper pagination, request-boundary validation, parameterized queries and response documentation meet the loaded project standards. Concurrent listing and order retry tests assert both calls return the same business ID.

### Spec

Verdict: `APPROVE`

Independent Spec review returned 0 findings. AC-01 through AC-08 are implemented and evidenced; no missing behavior, scope creep or incorrect implementation was found. Visual fidelity evidence is not required by the Spec.

### Advisory Resolution

Choice: `none`

Advisory remediation rounds: `0`

No Advisory findings were returned. Two MUST_FIX rounds were repaired and followed by complete verification and fresh parallel review.
