package com.utt.nf20.graph;

/**
 * Graph edge linking an origin vertex to a destination vertex.
 *
 * @author ahi
 */
public class Edge
{
	private Vertex originVertex;
	private Vertex destinationVertex;
	private int weight;

	public Edge()
	{
		this.originVertex = new Vertex();
		this.destinationVertex = new Vertex();
		this.weight = 0;
	}

	public Edge(Vertex originVertex, Vertex destinationVertex)
	{
		this.originVertex = originVertex;
		this.destinationVertex = destinationVertex;
	}

	public Edge(Vertex originVertex, Vertex destinationVertex, int weight)
	{
		this.originVertex = originVertex;
		this.destinationVertex = destinationVertex;
		this.weight = weight;
	}

	public int getWeight()
	{
		return weight;
	}

	public void setWeight(int weight)
	{
		this.weight = weight;
	}

	public Vertex getDestinationVertex()
	{
		return destinationVertex;
	}

	public void setDestinationVertex(Vertex destinationVertex)
	{
		this.destinationVertex = destinationVertex;
	}

	public Vertex getOriginVertex()
	{
		return originVertex;
	}

	public void setOriginVertex(Vertex originVertex)
	{
		this.originVertex = originVertex;
	}
}
