# Bank Account Management System

A Java Swing desktop application for managing a bank: login, dashboard with chart,
three account types, PIN security, deposits, withdrawals, transfers, interest,
statements with CSV export, and automatic saving to a file.

**Login:** `admin` / `admin123`  (use **Load Demo Data** on the Dashboard to get sample accounts, PIN `1234`)

## Features
- Admin login with hashed password and a 3-attempt limit
- Dashboard: statistics cards, balance-by-type bar chart, recent transactions
- Open **Savings**, **Current** or **Fixed Deposit** accounts with a 4-digit PIN
- Search, filter and sort the account table; view details; freeze/unfreeze; change PIN; close
- Deposit, withdraw and transfer (PIN required); daily limit of Tk 50,000
- Savings: minimum balance Tk 500, 5% interest | Current: overdraft Tk 5,000 | Fixed Deposit: 8% interest, 5% early-withdrawal penalty
- Statement per account with type filter and **Export CSV**
- All data is saved automatically to `bank_data.dat` and loaded on start

## OOP Concepts Used
| Concept | Where |
|---|---|
| Abstraction | `Person`, `Account` (abstract classes with abstract methods) |
| Inheritance | `Customer extends Person`; `SavingsAccount`, `CurrentAccount`, `FixedDepositAccount extend Account` |
| Polymorphism | accounts are handled as `Account`; `getAvailableBalance()`, `calculateInterest()`, `getAccountType()`, `calculateFee()` behave differently per type |
| Method overriding | child classes override the hooks of `Account` |
| Method overloading | `deposit(double)` / `deposit(double, String)`, `withdraw(double)` / `withdraw(double, String)` |
| Interface | `Transactable` (implemented by `Account`) |
| Encapsulation | private fields, balance has no setter, PIN stored only as a hash |
| Template method | `Account.debitWithChecks()` fixes the steps, subclasses supply the rules |
| Exception handling | 7 custom exceptions under `BankException` |
| Enum | `TransactionType` |
| static / final | ID counters, constants such as `MIN_BALANCE`, `DAILY_LIMIT` |
| Collections | `LinkedHashMap`, `ArrayList`, `Map.merge` |
| File I/O + Serialization | `FileStorage`, `StatementExporter` |
| Inner / anonymous classes, lambdas | table renderers, row filter, event listeners |
| Packages | `main`, `model`, `exception`, `service`, `ui`, `util` |

## Project Structure
```
src/
 +-- main/       Main
 +-- model/      Person, Customer, Account, SavingsAccount, CurrentAccount,
 |               FixedDepositAccount, Transactable, Transaction, TransactionType
 +-- exception/  BankException + 6 specific exceptions
 +-- service/    BankService, AuthService, FileStorage, StatementExporter
 +-- ui/         LoginFrame, MainFrame, DashboardPanel, AccountsPanel,
 |               TransactionPanel, HistoryPanel, Theme, StyledButton, ...
 +-- util/       Validator, SecurityUtil
```

## How to Run
**Eclipse:** File > Import > Existing Projects into Workspace > select this folder > run `main/Main.java`.

**Command line:** `./run.sh` (Linux/Mac) or `run.bat` (Windows). Requires JDK 11 or newer.
