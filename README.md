# Hospital Workflow Simulator

**Academic simulation only. Do not use this application as a medical decision tool.** All sample records are fictional. The priority ranks are classroom inputs, and the recommendation compares lines in the simulated hospital. Use fictional data when adding records.

This Java console application follows a patient from registration and triage through department routing, service, transfers, and discharge. It starts with eight fictional patients that demonstrate several stages of the workflow.

## Run locally

Install a full JDK 11 or later. Run these commands from this folder. The project uses the JDK directly and has no external dependencies.
If the `java` command does not resolve to your JDK, use the executable from the JDK's `bin` directory.

```sh
java tools/Build.java run
java tools/Build.java test
java tools/Build.java benchmark
java tools/Build.java build
```

Use `java tools/Build.java run --empty` to start without sample records. The build command creates `build/hospital-workflow-simulator.jar`, which you can run with `java -jar build/hospital-workflow-simulator.jar`. Records and administrative edits live in memory and reset whenever you restart the application.

## Navigate the menu

| Main menu | Actions |
| --- | --- |
| **1. Patient visits** | Register, start a return visit, discharge, and view visit history |
| **2. Triage & waiting lines** | Set a simulated triage rank, call the next patient, see line counts, and preview priority cases |
| **3. Department routing** | Route or transfer a patient, explore the graph, and get a routine desk recommendation |
| **4. Search & reports** | Find a patient, sort the patient report, and view discharge records |
| **5. Administration** | Edit a name or administrative note and undo the last edit |

Each action returns you to its section. Press **0** in a section to go back to the main menu. Press **0** in the main menu to exit.

## Try the sample workflow

1. Open **Triage & waiting lines** and choose **View waiting lines**, then **Preview priority cases**. The sample preview shows IDs 103, 101, and 109 in that order.
2. In the same section, choose **Call next patient** and select **General Care**. Go back and choose **Department routing → Route or transfer a patient** to send patient 103 to Lab. Call the patient from Lab, then use **Patient visits → Discharge a patient**.
3. Open **Patient visits → View visit history** for patient 103 and **Search & reports → View discharge records** to see the discharge entry. Use **Patient visits → Start a return visit** with discharged patient ID 102 to open a new visit under the same ID.
4. Try **Department routing → Recommend a routine desk** with ID 106. Choose **Explore department graph** in the same section to compare BFS and DFS visit order and see a shortest route.
5. Under **Search & reports**, choose a search method with **Find a patient** or compare sort methods with **Sort patient report**. Under **Administration**, make a fictional edit and use **Undo last admin edit** to reverse it.

## Workflow rules

- Each new patient has a unique positive integer ID. A return visit reuses the ID after discharge. Each visit moves through `REGISTERED → TRIAGED → WAITING → IN_SERVICE → DISCHARGED`. A transfer from `IN_SERVICE` joins another department's waiting line and returns the visit to `WAITING`.
- Each service department has two lines. Ranks **1–3** enter a custom min-heap and rank **1** comes first. Equal ranks are ordered by arrival at the waiting line. Ranks **4–5** share a custom FIFO queue and keep their arrival order regardless of rank. A department calls its priority line first, so a steady stream of priority cases may delay routine cases. Transfers get a new arrival number and keep their assigned rank.
- **Preview priority cases** builds a read-only snapshot using Java's `PriorityQueue` with the same rank-and-arrival comparator. Dispatch uses the department's custom heap or FIFO queue.
- BFS supplies a minimum-hop transfer route in the undirected department graph. DFS displays depth-first visit order. Both follow the order in which edges were added when there is a choice.
- The routine recommendation compares General Care and Outpatient Care for a triaged patient with rank 4 or 5. It picks the smallest score, calculated as `hops + 2 × priority cases waiting + routine cases waiting`. Ties favor fewer hops, then General Care. The score uses current line counts and has no time unit. The operator chooses the destination separately.
- Each patient's linked list stores visit events, including return visits and administrative changes. The custom stack reverses the most recent name or note change and appends an undo event to the history. Discharge records capture the ID, visit number, name, department, note, and timestamp at discharge.

```mermaid
graph LR
    R[Registration] --- G[General Care]
    R --- O[Outpatient Care]
    G --- L[Lab]
    G --- I[Imaging]
    O --- L
    I --- B[Observation]
    L --- B
```

## Source and verification

| Location | Contents |
| --- | --- |
| `src/main/java/hospital` | Console menu, workflow, sample records, and domain classes |
| `src/main/java/hospital/structures` | Custom linked list, stack, queue, min-heap, and ID BST |
| `src/main/java/hospital/algorithms` | Five comparison sorts and three searches |
| `src/main/java/hospital/graph` | Adjacency lists, BFS, DFS, and path reconstruction |
| `src/test/java/hospital` | Automated structure, algorithm, workflow, and console checks |
| `src/benchmark/java` | Reproducible sort and search timings |
| `tools/Build.java` | Dependency-free JDK launcher, compiler, and JAR packager |
| `.github/workflows/ci.yml` | Test and JAR checks for JDK 11 and 21 on Linux and Windows |

Menu reports sort a copy of the registration list. Name reports ignore case and break name ties by patient ID. Sequential search uses registration order. Both binary search options use the BST's ascending ID traversal to prepare a sorted array.

See [Time and space complexity](docs/complexity.md) for Big-O analysis and [Benchmark report](docs/benchmark.md) for the measured results and input conditions.
