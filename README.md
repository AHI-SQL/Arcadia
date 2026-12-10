# Arcadia

## Overview

Arcadia is a desktop Java application, first written in 2011 for the NF20 course of the Université de Technologie de Troyes (UTT), to study shortest paths and project scheduling. The application provides a Swing-based graphical interface that lets a user load problem instances from data files and then run classical graph-processing routines on them.

The repository currently contains two main functional areas:

- Shortest-path analysis on weighted directed graphs.
- Project scheduling analysis based on precedence constraints.

The shortest-path feature works on an adjacency matrix; the scheduling feature works on a graph of vertex and edge objects.

## What The Application Does

### 1. Shortest Path Tab

The first tab of the GUI is dedicated to shortest-path computation on a directed weighted graph loaded from an instance file.

Once a file is selected, the application:

- Parses the number of nodes and arcs.
- Builds an adjacency matrix representation of the graph.
- Displays every edge in a table.
- Lets the user choose a source vertex.
- Computes minimum costs from that source to every other vertex.
- Displays the resulting distances in a second table.

Two algorithms are exposed through the interface:

- Bellman-Ford
- Dijkstra

Both algorithms are implemented in `src/io/github/ahisql/arcadia/model/InstanceGraph.java`.

### 2. Project Scheduling Tab

The second tab focuses on project scheduling from a precedence-constrained task file. In practice, the application reads tasks and dependencies, builds an internal directed acyclic graph-like structure, performs a depth-first traversal to obtain a topological order, and then computes a maximum-duration path through the scheduling graph.

This is used to estimate the minimum total duration of a project under task precedence constraints.

The main entry point for this workflow is:

- `src/io/github/ahisql/arcadia/graph/SchedulingAlgorithm.java`

The supporting file parser is:

- `src/io/github/ahisql/arcadia/dataaccess/SchedulingDataAccess.java`

## Architecture

```text
src/io/github/ahisql/arcadia/
|-- view/MainWindow.java, MainWindow.form    Swing window (NetBeans form)
|-- model/InstanceGraph.java                 shortest paths: adjacency matrix, Bellman-Ford, Dijkstra
|-- graph/Graph.java, Vertex.java, Edge.java directed graph used by the scheduling feature
|-- graph/SchedulingAlgorithm.java           critical path method (minimum project duration)
|-- dataaccess/SchedulingDataAccess.java     reader of scheduling files
`-- utility/LineParser.java                  reads the integers of an instance-file line
```

The project has no external dependency.

## Algorithms

### Bellman-Ford

`InstanceGraph.runBellmanAlgorithm` relaxes every arc until the costs no longer change. Negative costs are allowed; if a negative-cost cycle can be reached from the origin node, the computation stops with an error after `NB_NODES` passes instead of looping forever.

### Dijkstra

`InstanceGraph.runDijkstraAlgorithm` repeatedly settles the closest node not visited yet. It needs non-negative costs: on a graph with a negative arc it reports an error and points to Bellman-Ford.

A node that cannot be reached from the origin is shown as `unreachable` in the results table.

### Project scheduling

`SchedulingAlgorithm.findMinimumDuration`:

- adds a synthetic START task before every task without predecessor, and a synthetic FINISH task after every task without successor;
- sorts the tasks topologically with a depth-first search (a cycle in the constraints is reported as an error);
- propagates the earliest start date of each task in that order;
- returns the earliest start date of FINISH, which is the minimum duration of the project (the length of the critical path).

## Input Files

Two sample files are in `samples/`.

Shortest path (`samples/Instance_PCC.dat`): nodes are numbered from 0, one arc per line (origin, destination, cost); an arc of cost 0 is a real arc.

```text
NB_NODES     5
NB_ARCS      10

LIST_OF_ARCS COST
0   1   10
0   3   5
...
END
```

Project scheduling (`samples/Instance_Projet.dat`): four header lines, one task per line (number, duration), then the constraints, one per line: the task, then the tasks that can only start once it is finished.

```text
NB_TASKS       5
NB_CONSTRAINTS 3

TASKS DURATION
0     3
1     5
...
CONSTRAINTS
0     2
1     2
END
```

A file that does not follow this layout (missing section, arc outside the nodes, unknown task) is rejected with a message.

## Build And Run

NetBeans / Ant project, Java 11 or later, main class `io.github.ahisql.arcadia.view.MainWindow`.

```bash
ant clean jar
java -jar dist/Arcadia.jar
```

In the window, choose a `.dat` file in the `Shortest Path` tab or in the `Project Scheduling` tab, then run an algorithm.

## Tests

No test suite is stored in the repository. On 2026-12-10 the code was checked against the 26 instance files of the course (5 to 1,000 nodes): Bellman-Ford and Dijkstra agree on every file, and match an independent Dijkstra implementation; the sample project gives a minimum duration of 7, computed by hand.

## Authors

The application credits the following authors in the GUI:

- HALOUI Amine
- JALOUZET Jeremie
- XU Jiahuan

## Repository Status

The code, comments and labels are in English. The report of the project (`report/`) is in French.
