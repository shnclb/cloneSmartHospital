# Time and space complexity

The tables use `n` for the number of records or elements, `h` for BST height, `V` for departments, and `E` for transfers. Auxiliary space counts temporary memory beyond the input and returned output. The time bounds assume constant-time key comparisons and expected constant-time graph hash operations. A name comparison can take time proportional to the length of the compared names.

## Data structures and workflow

| Operation | Time | Auxiliary space |
| --- | --- | --- |
| Visit list append using tail pointer | O(1) | O(1) |
| Visit list get at index `i` | O(i + 1), O(n) worst | O(1) |
| Visit history traversal | O(n) | O(1) |
| Stack push, pop, or peek | O(1) | O(1) |
| FIFO offer, poll, or peek | O(1) | O(1) |
| Heap minimum | O(1) | O(1) |
| Heap offer | O(log n) amortized, O(n) on array growth | O(1) for sifting, O(n) on array growth |
| Heap remove minimum | O(log n) | O(1) |
| BST insert or find | O(h), O(log n) when balanced, O(n) when skewed | O(1) |
| BST in-order snapshot | O(n) | O(h) plus O(n) returned output |
| BFS, DFS, or minimum-hop path | O(V + E) | O(V) |
| Routine recommendation after ID lookup | O(k(V + E)) for `k` candidate desks | O(V) |
| Global priority preview | O(n + p log p) for `p` pending priority cases | O(p) |
| Discharge after ID lookup | O(1) amortized, O(d) if the discharge list grows at `d` existing records | O(1) ordinarily, O(d) on list growth |
| Discharge report snapshot for `d` records | O(d) | O(d) including returned output |

The list, stack, queue, heap, and BST each retain O(n) storage. Department adjacency lists retain O(V + E) storage. Registration combines BST insertion and an amortized constant-time append to registration order. Routing locates the patient, runs BFS, then adds an entry to the destination heap or FIFO queue. Calling the next patient uses the relevant removal operation. Routine recommendation runs BFS once per candidate. The sample hospital has two candidates.

## Sorting

| Algorithm | Best time | Average time | Worst time | Auxiliary space | Stable |
| --- | --- | --- | --- | --- | --- |
| Bubble with early exit | O(n) | O(n²) | O(n²) | O(1) | Yes |
| Selection | O(n²) | O(n²) | O(n²) | O(1) | No |
| Insertion | O(n) | O(n²) | O(n²) | O(1) | Yes |
| Merge | O(n log n) | O(n log n) | O(n log n) | O(n) | Yes |
| Quick with a middle pivot | O(n log n) | O(n log n) | O(n²) | O(log n) worst | No |

Merge sort allocates one O(n) buffer and uses O(log n) recursive stack space. Quick sort recursively processes the smaller partition and loops over the other one. This keeps stack space O(log n) even for poorly balanced partitions. A menu report also creates an O(n)-element array before calling the selected algorithm.

## Searching

| Algorithm | Best time | Worst time | Auxiliary space |
| --- | --- | --- | --- |
| Sequential | O(1) | O(n) | O(1) |
| Binary, iterative | O(1) | O(log n) | O(1) |
| Binary, recursive | O(1) | O(log n) | O(log n) worst |

Each binary search requires an array sorted by ascending ID. In the menu, preparing it with an in-order BST traversal takes O(n) time and O(n) space including the array and snapshot. Menu sequential search also makes an O(n) array snapshot. The BST lookup option searches the tree directly. The benchmark prepares input outside the timed search section.
