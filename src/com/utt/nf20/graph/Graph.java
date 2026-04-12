package com.utt.nf20.graph;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Generic graph structure used by the legacy algorithms.
 *
 * @author ahi
 */
public class Graph
{
	private ArrayList<Vertex> vertices;
	private ArrayList<Edge> edges;

	public Graph()
	{
		this.vertices = new ArrayList<Vertex>();
		this.edges = new ArrayList<Edge>();
	}

	public Graph(ArrayList<Vertex> vertices, ArrayList<Edge> edges)
	{
		this.vertices = vertices;
		this.edges = edges;
	}

	public ArrayList<Vertex> getVertices()
	{
		return vertices;
	}

	public void setVertices(ArrayList<Vertex> vertices)
	{
		this.vertices = vertices;
	}

	public ArrayList<Edge> getEdges()
	{
		return edges;
	}

	public void setEdges(ArrayList<Edge> edges)
	{
		this.edges = edges;
	}

	public ArrayList<Edge> getEdgesByVertex(Vertex vertex)
	{
		LinkedList<Edge> temporaryEdges = new LinkedList<Edge>();

		for (Edge edge : vertex.getConnectedEdges())
		{
			temporaryEdges.add(edge);
		}

		return new ArrayList<Edge>(temporaryEdges);
	}

	public Vertex findVertex(int vertexNumber)
	{
		for (Vertex vertex : getVertices())
		{
			if (vertexNumber == vertex.getVertexNumber())
			{
				return vertex;
			}
		}

		return null;
	}
}
