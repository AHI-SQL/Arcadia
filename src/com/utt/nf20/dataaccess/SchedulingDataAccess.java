package com.utt.nf20.dataaccess;

import com.utt.nf20.graph.Edge;
import com.utt.nf20.graph.Graph;
import com.utt.nf20.graph.Vertex;
import com.utt.nf20.utility.Utility;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads project-scheduling data from a constraint file.
 *
 * @author ahi
 */
public class SchedulingDataAccess
{
	private BufferedReader fileReader;
	private String currentLine = "";
	private int vertexNumber = 0;
	private ArrayList<Vertex> vertices = new ArrayList<Vertex>();
	private ArrayList<Edge> edges = new ArrayList<Edge>();
	private Vertex startVertex;
	private Vertex endVertex;
	private Vertex dummyStartVertex;
	private Vertex dummyEndVertex;
	private Graph schedulingGraph = new Graph();

	public SchedulingDataAccess(String fileName)
	{
		readEdgesFromFile(fileName);
		buildPredecessorSuccessorLinks();
	}

	public void readEdgesFromFile(String fileName)
	{
		try
		{
			dummyStartVertex = new Vertex(11111);
			vertices.add(dummyStartVertex);
			fileReader = new BufferedReader(new FileReader(fileName));

			for (int i = 0; i < 4; i++)
			{
				fileReader.readLine();
			}

			while ((currentLine = fileReader.readLine()) != null)
			{
				if (currentLine.equals("CONSTRAINTS"))
				{
					readConstraintsFromFile();
					dummyEndVertex = new Vertex(99999);
					vertices.add(dummyEndVertex);
					fileReader.close();
					break;
				}

				currentLine = currentLine.replace("\t", " ");
				StringTokenizer tokenElement = new StringTokenizer(currentLine, " ");

				vertexNumber = Integer.parseInt(tokenElement.nextToken());
				startVertex = new Vertex(vertexNumber);
				vertices.add(startVertex);

				int remainingTokens = tokenElement.countTokens();
				for (int i = 0; i < remainingTokens; i++)
				{
					startVertex.setWeight(Integer.parseInt(tokenElement.nextElement().toString()));
				}
			}
		}
		catch (Exception ex)
		{
			Logger.getLogger(SchedulingDataAccess.class.getName()).log(Level.SEVERE, null, ex);
		}
	}

	public void readConstraintsFromFile()
	{
		try
		{
			while ((currentLine = fileReader.readLine()) != null)
			{
				if (currentLine.equals("END"))
				{
					break;
				}

				currentLine = currentLine.replace("\t", " ");
				StringTokenizer tokenElement = new StringTokenizer(currentLine, " ");
				vertexNumber = Integer.parseInt(tokenElement.nextToken());
				startVertex = Utility.find(vertices, vertexNumber);

				int remainingTokens = tokenElement.countTokens();
				for (int i = 0; i < remainingTokens; i++)
				{
					endVertex = Utility.find(vertices, Integer.parseInt(tokenElement.nextElement().toString()));
					endVertex.getPredecessorList().add(startVertex);
					startVertex.getNeighborVertices().add(endVertex);
				}

				edges.add(new Edge(startVertex, endVertex));
			}
		}
		catch (IOException ex)
		{
			Logger.getLogger(SchedulingDataAccess.class.getName()).log(Level.SEVERE, null, ex);
		}
	}

	public void buildPredecessorSuccessorLinks()
	{
		for (Vertex vertex : vertices)
		{
			if (vertex.getPredecessorList().size() == 0)
			{
				if (vertex.getVertexNumber() != 99999 && vertex.getVertexNumber() != 11111)
				{
					vertex.getPredecessorList().add(dummyStartVertex);
				}
			}

			if (vertex.getNeighborVertices().size() == 0)
			{
				if (vertex.getVertexNumber() != 99999 && vertex.getVertexNumber() != 11111)
				{
					vertex.getNeighborVertices().add(dummyEndVertex);
				}
			}
		}

		for (Vertex vertex : vertices)
		{
			if (vertex.getNeighborVertices().size() == 1)
			{
				if (vertex.getNeighborVertices().get(0).getVertexNumber() == 99999
						&& vertex.getVertexNumber() != 99999)
				{
					dummyEndVertex.getPredecessorList().add(vertex);
				}
			}

			if (vertex.getPredecessorList().size() == 1)
			{
				if (vertex.getPredecessorList().get(0).getVertexNumber() == 11111)
				{
					dummyStartVertex.getNeighborVertices().add(vertex);
				}
			}
		}

		for (Vertex vertex : vertices)
		{
			for (Vertex neighborVertex : vertex.getNeighborVertices())
			{
				Edge edge = new Edge(vertex, neighborVertex, vertex.getWeight());
				vertex.getConnectedEdges().add(edge);
			}
			vertex.setWeight(-99999);
		}

		schedulingGraph.setVertices(vertices);
		schedulingGraph.setEdges(edges);
	}

	public ArrayList<Vertex> getVertices()
	{
		return vertices;
	}

	public void setVertices(ArrayList<Vertex> vertices)
	{
		this.vertices = vertices;
	}

	public Graph getSchedulingGraph()
	{
		return schedulingGraph;
	}

	public void setSchedulingGraph(Graph schedulingGraph)
	{
		this.schedulingGraph = schedulingGraph;
	}
}
