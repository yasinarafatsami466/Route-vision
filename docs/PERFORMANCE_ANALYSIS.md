# Performance Analysis Worksheet

## Purpose

The CSE222 guideline asks for analysis of trade-offs between concurrency/thread-safety and performance/response time, plus profiling and unit tests. This document separates algorithmic expectations from measured results. **No benchmark values are fabricated.**

## Theoretical complexity

Let:
- `B` = number of buses
- `R` = number of routes
- `D` = number of drivers
- `U` = number of user accounts
- `T` = number of stored trip updates

| Operation | Current approach | Theoretical time | Notes |
|---|---|---:|---|
| Login | Linear scan through users, password hash verification | O(U) comparisons + one PBKDF2 verification | Hashing cost dominates each candidate verification; compare email before verifying |
| Search buses by route | Nested bus/route scan | O(B × R) | Could use a route-ID map/index if dataset grows |
| Find driver by name | Linear scan | O(D) | Appropriate for a small lab dataset |
| Assign driver | Scan driver list and bus list | O(D + B) | Synchronized to prevent duplicate assignment races |
| Read all bus records | Build table rows from list | O(B) | UI table creation also depends on row count |
| Save latest trip update | Linear scan for existing bus update | O(T) | Synchronized critical section; one latest update per bus |
| Snapshot trip updates | Copy list | O(T) time and O(T) extra space | Snapshot avoids iterating the mutable list outside the lock |
| TCP status response | Accept + worker task + counts | O(1) count reads from collection sizes | Actual latency depends on OS scheduling and socket setup |

## Measurement plan

Run each case on the same machine/JDK. Use at least 5 runs after one warm-up run and record median or average consistently. Record the environment and dataset size.

| Experiment | Dataset / clients | Measurement | Run 1 | Run 2 | Run 3 | Run 4 | Run 5 | Average / median |
|---|---|---|---|---|---|---|---|---|
| Login | 3 / 100 / 1,000 users | ms per login | | | | | | |
| Route search | 10 / 100 / 1,000 buses | ms per search | | | | | | |
| Driver assignment | 10 / 100 / 1,000 drivers | ms per assignment | | | | | | |
| Trip update | 1 / 10 / 50 concurrent clients | ms per update | | | | | | |
| TCP status | 1 / 5 / 20 concurrent clients | response time (ms) | | | | | | |
| GUI responsiveness | During TCP request | UI remains responsive? | | | | | | |

## Trade-off discussion prompts

1. **Synchronization vs throughput:** Synchronizing repository operations prevents concurrent modifications from corrupting shared lists, but a shared monitor can serialize writes. For this small classroom project, correctness and clarity are prioritized over maximum throughput.
2. **Snapshots vs memory:** Returning a copied list lets a reader iterate without holding a lock, but temporarily allocates additional memory proportional to the collection size.
3. **Thread pool vs one thread per client:** The `ExecutorService` keeps socket handling away from the Swing UI and reuses worker threads. A cached pool is simple for a demonstration; a bounded pool would be safer under untrusted high connection volume.
4. **In-memory storage vs database:** Collections keep the project beginner-friendly and avoid external setup, but all data is lost on exit and the app is not a true multi-process shared system.

## Results section to complete

After running the measurements, add:
- Machine/OS/JDK details.
- Dataset sizes and client counts.
- Measurement method and number of trials.
- Actual results and any outliers.
- Interpretation and limitations.

Do not convert theoretical complexity into a measured performance claim.


## File persistence notes

Route Vision stores a serialized snapshot of its collections in `~/.routevision/routevision-data.ser`. Each successful mutation writes a complete snapshot to a temporary file and replaces the previous file. This keeps the implementation beginner-friendly and avoids adding a database dependency, but save time grows with the total amount of stored data. This is suitable for a small lab prototype, not a high-volume multi-user production system. Measure save/load time on the target laptop and enter actual values in the measurement table; no benchmark values are assumed here.
