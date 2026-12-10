package io.github.ahisql.arcadia.graph;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertex of a directed graph. In the scheduling graph, a vertex is a task and its weight is the
 * task duration.
 *
 * @author ahi
 */
public class Vertex
{
	/** State of a vertex during a depth-first search. */
	public enum Color
	{
		/** Not visited yet. */
		WHITE,
		/** Being visited: some of its successors are still being explored. */
		GRAY,
		/** Visited, together with all its successors. */
		BLACK
	}

	private final int number;
	private int weight;
	private Vertex predecessor;
	private Color color = Color.WHITE;
	private final List<Vertex> predecessors = new ArrayList<Vertex>();
	private final List<Vertex> successors = new ArrayList<Vertex>();
	private final List<Edge> outgoingEdges = new ArrayList<Edge>();

	public Vertex(int number)
	{
		this.number = number;
	}

	public int getNumber()
	{
		return number;
	}

	public int getWeight()
	{
		return weight;
	}

	public void setWeight(int weight)
	{
		this.weight = weight;
	}

	/** Predecessor on the longest path found so far (the critical path of the project). */
	public Vertex getPredecessor()
	{
		return predecessor;
	}

	public void setPredecessor(Vertex predecessor)
	{
		this.predecessor = predecessor;
	}

	public Color getColor()
	{
		return color;
	}

	public void setColor(Color color)
	{
		this.color = color;
	}

	/** Vertices that must be finished before this one starts. */
	public List<Vertex> getPredecessors()
	{
		return predecessors;
	}

	/** Vertices that can only start once this one is finished. */
	public List<Vertex> getSuccessors()
	{
		return successors;
	}

	public List<Edge> getOutgoingEdges()
	{
		return outgoingEdges;
	}
}
