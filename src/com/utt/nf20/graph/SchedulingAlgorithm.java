package com.utt.nf20.graph;

import com.utt.nf20.dataaccess.SchedulingDataAccess;
import java.util.LinkedList;

/**
 * Project-scheduling algorithm based on a topological traversal.
 *
 * @author ahi
 */
public class SchedulingAlgorithm
{
	private SchedulingDataAccess schedulingDataAccess;
	private int vertexTimestamp;
	private LinkedList<Vertex> topologicalOrder;

	public SchedulingAlgorithm(String fileName)
	{
		topologicalOrder = new LinkedList<Vertex>();
		schedulingDataAccess = new SchedulingDataAccess(fileName);
	}

	private void depthFirstSearch()
	{
		for (Vertex vertex : schedulingDataAccess.getVertices())
		{
			vertex.setColor("White");
			vertex.setPredecessor(null);
		}

		for (Vertex vertex : schedulingDataAccess.getVertices())
		{
			if (vertex.getColor().equals("White"))
			{
				depthFirstVisit(vertex);
			}
		}
	}

	private void depthFirstVisit(Vertex vertex)
	{
		vertexTimestamp++;
		vertex.setDiscoveryDate(vertexTimestamp);
		vertex.setColor("Gray");

		for (Edge edge : vertex.getConnectedEdges())
		{
			if (edge.getDestinationVertex().getColor().equals("White"))
			{
				edge.getDestinationVertex().setPredecessor(vertex);
				depthFirstVisit(edge.getDestinationVertex());
			}
		}

		vertex.setColor("Black");
		vertexTimestamp++;
		vertex.setFinishDate(vertexTimestamp);
		topologicalOrder.addFirst(vertex);
	}

	public int findMaximumDuration()
	{
		depthFirstSearch();
		schedulingDataAccess.getSchedulingGraph().getVertices().get(0).setWeight(0);
		int maximumDuration = 0;
		int temporaryMaximumDuration = 0;

		for (Vertex orderedVertex : topologicalOrder)
		{
			for (Edge edge : schedulingDataAccess.getSchedulingGraph().getEdgesByVertex(orderedVertex))
			{
				if (edge.getDestinationVertex().getWeight() < orderedVertex.getWeight() + edge.getWeight())
				{
					temporaryMaximumDuration = orderedVertex.getWeight() + edge.getWeight();
					edge.getDestinationVertex().setWeight(temporaryMaximumDuration);
					edge.getDestinationVertex().setPredecessor(orderedVertex);

					if (temporaryMaximumDuration > maximumDuration)
					{
						maximumDuration = temporaryMaximumDuration;
					}
				}
			}
		}

		return maximumDuration;
	}
}
