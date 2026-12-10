package io.github.ahisql.arcadia.graph;

import java.util.ArrayList;
import java.util.List;

/**
 * Directed graph made of {@link Vertex} objects; each vertex holds its outgoing edges.
 *
 * @author ahi
 */
public class Graph
{
	private final List<Vertex> vertices = new ArrayList<Vertex>();

	public List<Vertex> getVertices()
	{
		return vertices;
	}

	public void addVertex(Vertex vertex)
	{
		vertices.add(vertex);
	}

	public void addEdge(Vertex origin, Vertex destination, int weight)
	{
		origin.getOutgoingEdges().add(new Edge(origin, destination, weight));
	}

	/**
	 * Returns the vertex with this number, or {@code null} if the graph has none.
	 */
	public Vertex findVertex(int number)
	{
		for (Vertex vertex : vertices)
		{
			if (vertex.getNumber() == number)
			{
				return vertex;
			}
		}

		return null;
	}
}
