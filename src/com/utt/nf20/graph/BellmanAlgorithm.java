package com.utt.nf20.graph;

import com.utt.nf20.dataaccess.DataAccess;
import java.util.Iterator;

/**
 * Legacy Bellman implementation built on the custom graph classes.
 *
 * @author ahi
 */
public class BellmanAlgorithm
{
	private Graph builtGraph;
	private Graph workingGraph;
	private DataAccess dataAccess = new DataAccess();
	private final int infiniteCost = 99999;

	public BellmanAlgorithm()
	{
		builtGraph = new Graph();
		workingGraph = new Graph();
		dataAccess.loadInformationFromFile();
		buildCompleteGraph();
		buildIncompleteGraph();
	}

	private void buildCompleteGraph()
	{
		int costIndex = 0;
		int firstVertexPass = 0;
		Vertex searchedVertex;
		Edge edge;

		for (Integer vertexNumber : dataAccess.getVertexNumbers())
		{
			builtGraph.getVertices().add(new Vertex(vertexNumber));

			if (firstVertexPass == 0)
			{
				workingGraph.getVertices().add(new Vertex(vertexNumber, null, 0));
			}
			else
			{
				workingGraph.getVertices().add(new Vertex(vertexNumber, null, infiniteCost));
			}

			firstVertexPass++;
		}

		for (Vertex vertex : builtGraph.getVertices())
		{
			Iterator<Integer> iterator = dataAccess.getNeighborsByVertex().iterator(vertex.getVertexNumber());
			while (iterator.hasNext())
			{
				Integer neighborNumber = iterator.next();
				searchedVertex = builtGraph.findVertex(neighborNumber);
				vertex.getNeighborVertices().add(searchedVertex);

				edge = new Edge(vertex, searchedVertex, dataAccess.getCosts().get(costIndex));
				vertex.getConnectedEdges().add(edge);
				costIndex++;
			}
		}

		System.out.println("Complete graph built.");
	}

	private void buildIncompleteGraph()
	{
		Vertex searchedVertex;
		Edge edge;
		int costIndex = 0;

		for (Vertex vertex : workingGraph.getVertices())
		{
			Iterator<Integer> iterator = dataAccess.getNeighborsByVertex().iterator(vertex.getVertexNumber());
			while (iterator.hasNext())
			{
				Integer neighborNumber = iterator.next();
				searchedVertex = workingGraph.findVertex(neighborNumber);
				vertex.getNeighborVertices().add(searchedVertex);

				edge = new Edge(vertex, searchedVertex, dataAccess.getCosts().get(costIndex));
				vertex.getConnectedEdges().add(edge);
				costIndex++;
			}
		}

		System.out.println("Incomplete graph built.");
	}

	public void runBellmanAlgorithm()
	{
		if (hasNoAbsorbingCycle())
		{
			for (int i = 0; i < 2; i++)
			{
				for (Vertex vertex : workingGraph.getVertices())
				{
					for (Edge edge : builtGraph.getEdgesByVertex(vertex))
					{
						if (edge.getDestinationVertex().getWeight()
								> (edge.getOriginVertex().getWeight() + edge.getWeight()))
						{
							edge.getDestinationVertex().setWeight(
									edge.getOriginVertex().getWeight() + edge.getWeight());
							edge.getDestinationVertex().setPredecessor(edge.getOriginVertex());
						}
					}
				}
			}

			System.out.println("Shortest-path computation finished.");
			printSummary();
		}
	}

	private boolean hasNoAbsorbingCycle()
	{
		for (Vertex vertex : builtGraph.getVertices())
		{
			for (Edge edge : builtGraph.getEdgesByVertex(vertex))
			{
				if (edge.getDestinationVertex().getWeight()
						> (edge.getOriginVertex().getWeight() + edge.getWeight()))
				{
					return false;
				}
			}
		}

		return true;
	}

	private void printSummary()
	{
		System.out.println(String.format("Vertex count: %d", workingGraph.getVertices().size()));

		for (Vertex vertex : workingGraph.getVertices())
		{
			System.out.println(String.format("Vertex number: %d, vertex weight: %d",
					vertex.getVertexNumber(), vertex.getWeight()));
		}
	}
}
