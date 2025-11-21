# Group Expense Settlement

An efficient Java-based solution to settle group expenses using both **Dinic's Max Flow algorithm** and a **Greedy minimum-transaction optimizer**. This project eliminates redundant payments and ensures either direct settlements or minimum possible number of transactions.

## 🚀 Features

* ✔ Compute net balances from raw IOUs
* ✔ Settle debts using **Dinic's Algorithm** (reduces intermediate chains)
* ✔ Compute **minimum number of transactions** using optimal Greedy strategy
* ✔ Improved complexity from naive O(n²) to O(E√V)
* ✔ Clean and well-structured Java implementation

## 🧠 Problem Statement

When multiple people owe money to each other (after trips, events, team outings), the number of raw transactions can become large and redundant. Many payments cancel each other out indirectly.

### Example

```
B → A : 30
C → A : 20
C → B : 10
D → B : 20
D → C : 10
```

After netting & flow settlement:

```
C → A : 20
D → A : 30
```

Reduces 5 raw transactions to just 2.

## 🧩 Approach

### 1️⃣ Net Balance Calculation

Each person's total owed/receivable amount is computed.

### 2️⃣ Dinic's Algorithm (Flow-based settlement)

* Build a graph: Source → Debtors → Creditors → Sink
* Use Dinic's Max Flow to push money from debtors to creditors
* Output direct payments only

### 3️⃣ Greedy Minimum-Transaction Solution

* Sort debtors and creditors
* Use two-pointer matching
* Guarantees **minimum number of final transactions**

## 📦 Project Structure

```
GroupExpenseSettlement/
│
├── src/
│   └── CombinedExpenseSettlement.java
│
└── README.md
```

## ▶️ How to Run

Compile:

```
javac src/CombinedExpenseSettlement.java
```

Run:

```
java src.CombinedExpenseSettlement
```

## 📊 Output Example

```
=== USING DINIC ===
User 3 pays User 1 : 20
User 4 pays User 1 : 30

=== MINIMUM TRANSACTIONS ===
Minimum total transactions = 2
```

## 🛠 Technologies Used

* Java
* Dinic's Max Flow Algorithm
* Greedy Optimization

## 📄 License

MIT License

## 👩‍💻 Author

**Akshita Jain**

Feel free to contribute or suggest improvements!
