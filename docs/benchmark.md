# Benchmark report

Reproduce the benchmark from the repository root with `java tools/Build.java benchmark`.

The recorded run used Oracle JDK 26.0.1 on 64-bit Windows 11 with a 12th Gen Intel Core i5-12450H and 12 JVM-visible logical processors. The source is compiled against the Java 11 API. Times are from a single JVM process and can vary with hardware, runtime warm-up, and system load.

## Input and timing

- Dataset sizes were **256**, **1,024**, and **4,096** synthetic patient IDs. At each size, the benchmark shuffled unique even IDs using a Fisher–Yates shuffle and seed `271828 + size`.
- Each sort trial began with an identical fresh copy of the shuffled array for that size. The timer covered sorting by ascending ID. Input copying and output verification were outside the timed section. Scratch work performed inside a sort, such as merge sort's buffer allocation, was timed.
- Each search trial used the same **2,048** queries, alternating present even IDs with absent odd IDs. Sequential search used the shuffled array. Both binary searches used the same ascending array. Data preparation was outside the timer. Per-query time is the median batch duration divided by 2,048.
- The benchmark ran six warm-up rounds at the largest size and nine measured trials per size, rotating algorithm order between trials. It reports medians measured with `System.nanoTime()`. Sorted results were checked against the expected order, and search batches were checked against the expected checksum.

## Measured sort results

Median microseconds per full sort (µs/sort).

| Algorithm | 256 records | 1,024 records | 4,096 records |
| --- | ---: | ---: | ---: |
| Bubble | 172.300 | 1,226.700 | 21,997.300 |
| Selection | 109.000 | 958.700 | 8,130.100 |
| Insertion | 28.300 | 414.400 | 6,754.800 |
| Merge | 15.700 | 97.600 | 450.700 |
| Quick | 12.600 | 84.000 | 404.000 |

Merge and Quick Sort had the lowest measured times at all three sizes. From 1,024 to 4,096 IDs, Insertion Sort took about 16.3 times as long, while Merge Sort took about 4.6 times as long.

## Measured search results

Median batch time normalized to nanoseconds per query (ns/query).

| Algorithm | 256 records | 1,024 records | 4,096 records |
| --- | ---: | ---: | ---: |
| Sequential | 72.90 | 150.15 | 873.24 |
| Binary, iterative | 74.76 | 62.55 | 84.13 |
| Binary, recursive | 81.49 | 69.29 | 100.93 |

Sequential search was slightly faster at 256 IDs in this run. At 4,096 IDs, iterative binary search took about one-tenth the per-query time of sequential search on the already prepared arrays. In the interactive menu, creating the sorted snapshot adds O(n) work before each binary search.
