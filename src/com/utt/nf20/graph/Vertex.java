package com.utt.nf20.graph;

import java.util.ArrayList;

/**
 * Graph vertex used by the legacy graph algorithms.
 *
 * @author ahi
 */
public class Vertex
{
	private int vertexNumber;
	private static int totalVertexCount;
	private int weight;
	private Vertex predecessor;
	private ArrayList<Vertex> neighborVertices = new ArrayList<Vertex>();
	private static ArrayList<Vertex> allVertices = new ArrayList<Vertex>();
	private ArrayList<Edge> connectedEdges = new ArrayList<Edge>();
	private ArrayList<Vertex> predecessorList = new ArrayList<Vertex>();
	private String color;
	private int discoveryDate;
	private int finishDate;

	public Vertex()
	{
		this.vertexNumber = 0;
		Vertex.allVertices.add(this);
	}

	public Vertex(int vertexNumber)
	{
		this.vertexNumber = vertexNumber;
		totalVertexCount++;
		Vertex.allVertices.add(this);
	}

	public Vertex(int vertexNumber, Vertex predecessor)
	{
		this.vertexNumber = vertexNumber;
		this.predecessor = predecessor;
		totalVertexCount++;
		Vertex.allVertices.add(this);
	}

	public Vertex(int vertexNumber, Vertex predecessor, int weight)
	{
		this.vertexNumber = vertexNumber;
		this.predecessor = predecessor;
		this.weight = weight;
		totalVertexCount++;
		Vertex.allVertices.add(this);
	}

	public int getVertexNumber()
	{
		return vertexNumber;
	}

	public void setVertexNumber(int vertexNumber)
	{
		this.vertexNumber = vertexNumber;
	}

	public static int getTotalVertexCount()
	{
		return totalVertexCount;
	}

	public int getWeight()
	{
		return weight;
	}

	public void setWeight(int weight)
	{
		this.weight = weight;
	}

	public Vertex getPredecessor()
	{
		return predecessor;
	}

	public void setPredecessor(Vertex predecessor)
	{
		this.predecessor = predecessor;
	}

	public ArrayList<Vertex> getNeighborVertices()
	{
		return neighborVertices;
	}

	public void setNeighborVertices(ArrayList<Vertex> neighborVertices)
	{
		this.neighborVertices = neighborVertices;
	}

	public ArrayList<Edge> getConnectedEdges()
	{
		return connectedEdges;
	}

	public void setConnectedEdges(ArrayList<Edge> connectedEdges)
	{
		this.connectedEdges = connectedEdges;
	}

	public ArrayList<Vertex> getPredecessorList()
	{
		return predecessorList;
	}

	public void setPredecessorList(ArrayList<Vertex> predecessorList)
	{
		this.predecessorList = predecessorList;
	}

	public String getColor()
	{
		return color;
	}

	public void setColor(String color)
	{
		this.color = color;
	}

	public int getDiscoveryDate()
	{
		return discoveryDate;
	}

	public void setDiscoveryDate(int discoveryDate)
	{
		this.discoveryDate = discoveryDate;
	}

	public int getFinishDate()
	{
		return finishDate;
	}

	public void setFinishDate(int finishDate)
	{
		this.finishDate = finishDate;
	}
}
