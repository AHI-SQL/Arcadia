package io.github.ahisql.arcadia.graph;

/**
 * Weighted directed edge from an origin vertex to a destination vertex.
 *
 * @author ahi
 */
public class Edge
{
	private final Vertex origin;
	private final Vertex destination;
	private final int weight;

	public Edge(Vertex origin, Vertex destination, int weight)
	{
		this.origin = origin;
		this.destination = destination;
		this.weight = weight;
	}

	public Vertex getOrigin()
	{
		return origin;
	}

	public Vertex getDestination()
	{
		return destination;
	}

	public int getWeight()
	{
		return weight;
	}
}
