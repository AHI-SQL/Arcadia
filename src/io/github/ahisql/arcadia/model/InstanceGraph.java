package io.github.ahisql.arcadia.model;

import io.github.ahisql.arcadia.utility.LineParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

/**
 * Weighted directed graph read from a shortest-path instance file, stored as an adjacency matrix,
 * with the Bellman-Ford and Dijkstra algorithms.
 * <p>
 * Layout of the file:
 * <pre>
 * NB_NODES     5
 * NB_ARCS      10
 *
 * LIST_OF_ARCS COST
 * 0   1   10      (origin node, destination node, cost)
 * ...
 * END
 * </pre>
 * Nodes are numbered from 0 to NB_NODES - 1.
 *
 * @author HALOUI Amine (ahi)
 * @author JALOUZET Jeremie
 * @author XU Jiahuan
 */
public class InstanceGraph
{
	/** Cost of a missing arc in the matrix, and minimum cost of a node that cannot be reached. */
	public static final int INFINITE_COST = Integer.MAX_VALUE;

	private int numberOfNodes;
	private int numberOfArcs;
	private int[][] adjacencyMatrix;

	public InstanceGraph(File file) throws IOException
	{
		BufferedReader reader = new BufferedReader(new FileReader(file));
		try
		{
			load(reader);
		}
		finally
		{
			reader.close();
		}

		if (adjacencyMatrix == null)
		{
			throw new IOException("No LIST_OF_ARCS section in " + file.getName());
		}
	}

	public int getNumberOfNodes()
	{
		return numberOfNodes;
	}

	public int getNumberOfArcs()
	{
		return numberOfArcs;
	}

	/** Cost of the arc from origin to destination, or {@link #INFINITE_COST} if there is none. */
	public int[][] getAdjacencyMatrix()
	{
		return adjacencyMatrix;
	}

	private void load(BufferedReader reader) throws IOException
	{
		String line;
		while ((line = reader.readLine()) != null)
		{
			try
			{
				if (line.startsWith("NB_NODES"))
				{
					numberOfNodes = LineParser.parseFirstInteger(line);
				}
				else if (line.startsWith("NB_ARCS"))
				{
					numberOfArcs = LineParser.parseFirstInteger(line);
				}
				else if (line.startsWith("LIST_OF_ARCS"))
				{
					readArcs(reader);
				}
			}
			catch (IllegalArgumentException ex)
			{
				throw new IOException(ex.getMessage(), ex);
			}
		}
	}

	private void readArcs(BufferedReader reader) throws IOException
	{
		if (numberOfNodes <= 0)
		{
			throw new IOException("NB_NODES must be given, and positive, before LIST_OF_ARCS");
		}

		adjacencyMatrix = new int[numberOfNodes][numberOfNodes];
		for (int[] row : adjacencyMatrix)
		{
			Arrays.fill(row, INFINITE_COST);
		}

		String line;
		while ((line = reader.readLine()) != null && !line.trim().startsWith("END"))
		{
			int[] values = LineParser.parseIntegers(line);
			if (values.length == 0)
			{
				continue;
			}
			if (values.length < 3)
			{
				throw new IOException("Invalid arc, expected origin, destination and cost: " + line);
			}

			int origin = values[0];
			int destination = values[1];
			if (!isNode(origin) || !isNode(destination))
			{
				throw new IOException("Arc outside nodes 0 to " + (numberOfNodes - 1) + ": " + line);
			}

			adjacencyMatrix[origin][destination] = values[2];
		}
	}

	private boolean isNode(int node)
	{
		return node >= 0 && node < numberOfNodes;
	}

	private boolean hasArc(int origin, int destination)
	{
		return adjacencyMatrix[origin][destination] != INFINITE_COST;
	}

	private int[] createInitialCosts(int initialNode)
	{
		int[] minimalCosts = new int[numberOfNodes];
		Arrays.fill(minimalCosts, INFINITE_COST);
		minimalCosts[initialNode] = 0;
		return minimalCosts;
	}

	/**
	 * Minimum cost from the initial node to every node; negative costs are allowed.
	 *
	 * @throws IllegalStateException if a negative-cost cycle can be reached from the initial node
	 */
	public int[] runBellmanAlgorithm(int initialNode)
	{
		int[] minimalCosts = createInitialCosts(initialNode);

		// Without a negative cycle, the costs no longer change after numberOfNodes - 1 passes.
		for (int pass = 0; pass < numberOfNodes; pass++)
		{
			boolean changed = false;

			for (int x = 0; x < numberOfNodes; x++)
			{
				if (minimalCosts[x] == INFINITE_COST)
				{
					continue;
				}

				for (int y = 0; y < numberOfNodes; y++)
				{
					if (hasArc(x, y) && minimalCosts[x] + adjacencyMatrix[x][y] < minimalCosts[y])
					{
						minimalCosts[y] = minimalCosts[x] + adjacencyMatrix[x][y];
						changed = true;
					}
				}
			}

			if (!changed)
			{
				return minimalCosts;
			}
		}

		throw new IllegalStateException("The graph contains a negative-cost cycle reachable from node " + initialNode);
	}

	/**
	 * Minimum cost from the initial node to every node.
	 *
	 * @throws IllegalStateException if the graph has a negative-cost arc: use Bellman-Ford instead
	 */
	public int[] runDijkstraAlgorithm(int initialNode)
	{
		for (int x = 0; x < numberOfNodes; x++)
		{
			for (int y = 0; y < numberOfNodes; y++)
			{
				if (hasArc(x, y) && adjacencyMatrix[x][y] < 0)
				{
					throw new IllegalStateException("Dijkstra's algorithm needs non-negative costs; arc "
							+ x + " -> " + y + " costs " + adjacencyMatrix[x][y] + ". Use Bellman-Ford.");
				}
			}
		}

		int[] minimalCosts = createInitialCosts(initialNode);
		boolean[] visitedNodes = new boolean[numberOfNodes];

		for (int k = 0; k < numberOfNodes; k++)
		{
			// Closest node not visited yet; stop when the remaining nodes cannot be reached.
			int x = -1;
			for (int y = 0; y < numberOfNodes; y++)
			{
				if (!visitedNodes[y] && minimalCosts[y] != INFINITE_COST
						&& (x == -1 || minimalCosts[y] < minimalCosts[x]))
				{
					x = y;
				}
			}
			if (x == -1)
			{
				break;
			}

			visitedNodes[x] = true;

			for (int y = 0; y < numberOfNodes; y++)
			{
				if (hasArc(x, y) && minimalCosts[x] + adjacencyMatrix[x][y] < minimalCosts[y])
				{
					minimalCosts[y] = minimalCosts[x] + adjacencyMatrix[x][y];
				}
			}
		}

		return minimalCosts;
	}
}
