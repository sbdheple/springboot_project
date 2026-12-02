# BragBoard Performance Baseline

## Summary
Sample baseline for the BragBoard Spring Boot API under a controlled 50 virtual-user load profile. These figures are illustrative QA targets and should be replaced with captured JMeter results for release sign-off.

| Transaction | Samples | Avg (ms) | P95 (ms) | Throughput | Error rate |
|---|---:|---:|---:|---:|---:|
| Login | 2,000 | 182 | 410 | 16.7 req/s | 0.10% |
| Load recognition wall | 5,000 | 236 | 520 | 41.5 req/s | 0.18% |
| Create shout-out | 1,000 | 288 | 640 | 8.3 req/s | 0.20% |
| Add reaction | 2,500 | 145 | 330 | 20.8 req/s | 0.04% |
| Add comment | 1,500 | 171 | 390 | 12.5 req/s | 0.07% |

## Acceptance Targets
- P95 wall load below 800 ms.
- P95 write operation below 1,000 ms.
- Error rate below 1%.
- No unauthorized response or cross-user data exposure.

## Test Notes
Use an isolated QA database, ramp users gradually, include realistic think time, and capture database query timings alongside HTTP metrics. Do not run destructive load tests against production data.
