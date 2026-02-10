# Deterministic Group Assignment Based on a 64-bit Hash

## Problem Overview

We need to deterministically assign an identifier to a group (A, B, C, or D) based on a **64-bit hash value** (`long`).

Each group represents a **percentage range** of the total hash space:

| Group | Range       | Percentage |
| ----- | ----------- | ---------- |
| A     | [0.0, 0.1)  | 10%        |
| B     | [0.1, 0.4)  | 30%        |
| C     | [0.4, 0.65) | 25%        |
| D     | [0.65, 1.0) | 35%        |

The key requirements are:

* Deterministic mapping (same input → same group)
* Uniform distribution
* Independence from the original identifier format

---

## Key Challenge: Signed vs Unsigned Long

In Java, `long` is **signed** and has the range:

```
[-2^63, 2^63 - 1]
```

However, a 64-bit hash (e.g., MurmurHash3, MD5-derived) conceptually spans:

```
[0, 2^64)
```

So the first step is to **reinterpret the signed `long` as an unsigned 64-bit value**.

---

## Step 1: Normalize the Hash to [0.0, 1.0)

```java
double normalized = (hashedIdentifier - (double) Long.MIN_VALUE)
        / Math.pow(2.0, 64);
```

### Why this works

1. Subtracting `Long.MIN_VALUE` shifts the signed range:

   ```
   [-2^63, 2^63 - 1] → [0, 2^64 - 1]
   ```
2. Dividing by `2^64` maps the value to:

   ```
   [0.0, 1.0)
   ```

This produces a **uniformly distributed double** suitable for percentage-based routing.

---

## Step 2: Map the Normalized Value to Groups

```java
if (normalized >= 0.0 && normalized < 0.1) {
    return "A";
} else if (normalized < 0.4) {      // [0.1, 0.4)
    return "B";
} else if (normalized < 0.65) {     // [0.4, 0.65)
    return "C";
} else if (normalized < 1.0) {      // [0.65, 1.0)
    return "D";
}
```

Important details:

* Ranges are **half-open** (`[start, end)`), preventing overlaps
* The checks are ordered, so each value matches exactly one group
* The full `[0.0, 1.0)` space is covered

---

## Determinism & Distribution Guarantees

This approach guarantees:

* **Deterministic behavior** – same hash → same group
* **Uniform distribution** – assuming the hash function is uniform
* **Stateless execution** – no external dependencies
* **Scalability** – works for any number of identifiers