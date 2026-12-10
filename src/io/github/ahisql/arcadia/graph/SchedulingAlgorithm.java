package io.github.ahisql.arcadia.graph;

import io.github.ahisql.arcadia.dataaccess.SchedulingDataAccess;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Computes the minimum duration of a project (critical path method).
 * <p>
 * A depth-first search gives a topological order of the tasks; the earliest start date of each
 * task is then propagated in that order. The minimum duration of the project is the earliest
 * start date of the synthetic FINISH task, that is the length of the longest path from START.
 *
 * @author ahi
 */
public class SchedulingAlgorithm
{
	private final SchedulingDataAccess schedulingData;

	public SchedulingAlgorithm(File file) throws IOException
	{
		schedulingData = new SchedulingDataAccess(file);
	}

	/**
	 * @throws IllegalStateException if the precedence constraints contain a cycle
	 */
	public int findMinimumDuration()
	{
		Map<Vertex, Integer> earliestStart = new HashMap<Vertex, Integer>();
		earliestStart.put(schedulingData.getStartVertex(), 0);

		for (Vertex task : sortTopologically())
		{
			Integer start = earliestStart.get(task);
			if (start == null)
			{
				continue;
			}

			for (Edge edge : task.getOutgoingEdges())
			{
				int successorStart = start + edge.getWeight();
				Integer currentStart = earliestStart.get(edge.getDestination());

				if (currentStart == null || successorStart > currentStart)
				{
					earliestStart.put(edge.getDestination(), successorStart);
					edge.getDestination().setPredecessor(task);
				}
			}
		}

		return earliestStart.get(schedulingData.getFinishVertex());
	}

	private List<Vertex> sortTopologically()
	{
		LinkedList<Vertex> order = new LinkedList<Vertex>();

		for (Vertex task : schedulingData.getGraph().getVertices())
		{
			task.setColor(Vertex.Color.WHITE);
			task.setPredecessor(null);
		}

		for (Vertex task : schedulingData.getGraph().getVertices())
		{
			if (task.getColor() == Vertex.Color.WHITE)
			{
				visit(task, order);
			}
		}

		return order;
	}

	private void visit(Vertex task, LinkedList<Vertex> order)
	{
		task.setColor(Vertex.Color.GRAY);

		for (Edge edge : task.getOutgoingEdges())
		{
			Vertex successor = edge.getDestination();

			if (successor.getColor() == Vertex.Color.GRAY)
			{
				throw new IllegalStateException("The precedence constraints contain a cycle through task "
						+ successor.getNumber());
			}

			if (successor.getColor() == Vertex.Color.WHITE)
			{
				visit(successor, order);
			}
		}

		task.setColor(Vertex.Color.BLACK);
		order.addFirst(task);
	}
}
