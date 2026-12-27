# Bank Management System

A REST API for a small bank, built with Java 17 and Spring Boot 4. Customers open accounts, deposit, withdraw and transfer money. Bank staff activate and block accounts, and an admin manages employees.

I first built this as a bootcamp project, then came back to fix its security and money-handling problems. [What I fixed](#what-i-fixed) lists them.

## Run it

You need Docker.

```bash
cp .env.example .env      # then choose your own passwords in .env
docker compose up --build
```

Open <http://localhost:8080/swagger-ui.html> to browse and try the API. Click **Authorize** and sign in as `admin` with your `ADMIN_PASSWORD`.

To run it without Docker, start MySQL, set `DB_PASSWORD` and `ADMIN_PASSWORD`, then run `mvn spring-boot:run`.

## Try it

```bash
# 1. Register a customer
curl -X POST localhost:8080/api/v1/customer/add-customer -H 'Content-Type: application/json' \
  -d '{"username":"sara","password":"password-123","name":"Sara","email":"sara@example.com","phoneNumber":"0500000000"}'

# 2. Open an account. It starts empty and inactive.
curl -X POST localhost:8080/api/v1/account/add -u sara:password-123

# 3. Activate it as staff, using the id from step 2
curl -X PUT localhost:8080/api/v1/account/active-account/1 -u admin:YOUR_ADMIN_PASSWORD

# 4. Deposit
curl -X PUT localhost:8080/api/v1/account/deposit/1 -u sara:password-123 \
  -H 'Content-Type: application/json' -d '{"amount": 250.00}'
```

## Who can do what

All paths start with `/api/v1`.

| Role | Endpoints |
|---|---|
| Anyone | `POST /customer/add-customer` |
| Customer | `GET /customer/get`, `PUT /customer/update/{id}`, `DELETE /customer/delete/{id}` (own profile only) |
| Customer | `POST /account/add`, `GET /account/get`, `DELETE /account/delete/{id}` (own accounts only) |
| Customer | `PUT /account/deposit/{id}`, `PUT /account/withdraw/{id}`, `PUT /account/transfer` |
| Employee | `GET /employee/get` |
| Employee, Admin | `PUT /account/active-account/{id}`, `PUT /account/block-account/{id}` |
| Admin | `POST /employee/add-employee`, `PUT /employee/update/{id}`, `DELETE /employee/delete/{id}` |
| Admin | `GET /account/get-all`, `GET /customer/get-all`, `GET /employee/get-all` |

## What I fixed

| Problem in the first version | Now |
|---|---|
| A transfer of a negative amount took money from the other account | Amounts must be positive, checked on the request and again in the service |
| Two requests at the same time could spend the same money | Each account row is locked during the operation, always in the same order to avoid deadlocks |
| A transfer could fail halfway, after taking the money | Both balances change in one transaction |
| Balances were `Double`, which can't hold amounts like 0.10 exactly | `BigDecimal` with two decimals |
| Customers could set their own balance and unblock their own account | New accounts start empty, and only staff activate or block them |
| Anyone could register as an employee | Only an admin adds employees |
| The ownership check was reversed: customers could edit others but not themselves | Customers can change only their own profile |
| The account list exposed password hashes | Responses contain only the fields the client needs |

## Tests

```bash
mvn test
```

The tests send requests through the real security rules, services and an in-memory H2 database. They cover each problem above, including parallel withdrawals and opposite transfers.

## Limits

This is a learning project, not a real bank. Customers deposit into their own accounts to simulate cash, there is no transaction history yet, and login uses HTTP Basic, which needs HTTPS outside your own machine.
