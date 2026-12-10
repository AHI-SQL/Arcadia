package io.github.ahisql.arcadia.dataaccess;

import io.github.ahisql.arcadia.graph.Graph;
import io.github.ahisql.arcadia.graph.Vertex;
import io.github.ahisql.arcadia.utility.LineParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Reads a project-scheduling instance file and builds its precedence graph.
 * <p>
 * Layout of the file:
 * <pre>
 * NB_TASKS       5
 * NB_CONSTRAINTS 3
 *
 * TASKS DURATION
 * 0     3          (task number, then its duration)
 * ...
 * CONSTRAINTS
 * 0     2          (task 2 can only start once task 0 is finished)
 * ...
 * END
 * </pre>
 * Each task becomes a vertex weighted by its duration. Two synthetic tasks of duration 0 frame the
 * graph: START precedes every task without predecessor, and every task without successor precedes
 * FINISH. Every edge leaving a task carries the duration of that task.
 *
 * @author ahi
 */
public class SchedulingDataAccess
{
	private static final int START_VERTEX_NUMBER = -1;
	private static final int FINISH_VERTEX_NUMBER = -2;
	private static final int HEADER_LINE_COUNT = 4;
	private static final String CONSTRAINTS_SECTION = "CONSTRAINTS";
	private static final String END_SECTION = "END";

	private final Graph graph = new Graph();
	private final Vertex startVertex = new Vertex(START_VERTEX_NUMBER);
	private final Vertex finishVertex = new Vertex(FINISH_VERTEX_NUMBER);

	public SchedulingDataAccess(File file) throws IOException
	{
		graph.addVertex(startVertex);

		BufferedReader reader = new BufferedReader(new FileReader(file));
		try
		{
			readTasks(reader);
			readConstraints(reader);
		}
		finally
		{
			reader.close();
		}

		graph.addVertex(finishVertex);
		linkStartAndFinish();
		createEdges();
	}

	public Graph getGraph()
	{
		return graph;
	}

	public Vertex getStartVertex()
	{
		return startVertex;
	}

	public Vertex getFinishVertex()
	{
		return finishVertex;
	}

	private void readTasks(BufferedReader reader) throws IOException
	{
		for (int i = 0; i < HEADER_LINE_COUNT; i++)
		{
			reader.readLine();
		}

		String line;
		while ((line = reader.readLine()) != null && !line.trim().equals(CONSTRAINTS_SECTION))
		{
			int[] values = LineParser.parseIntegers(line);
			if (values.length == 0)
			{
				continue;
			}

			Vertex task = new Vertex(values[0]);
			if (values.length > 1)
			{
				task.setWeight(values[values.length - 1]);
			}
			graph.addVertex(task);
		}
	}

	private void readConstraints(BufferedReader reader) throws IOException
	{
		String line;
		while ((line = reader.readLine()) != null && !line.trim().equals(END_SECTION))
		{
			int[] values = LineParser.parseIntegers(line);
			if (values.length == 0)
			{
				continue;
			}

			Vertex task = findTask(values[0]);
			for (int i = 1; i < values.length; i++)
			{
				Vertex successor = findTask(values[i]);
				task.getSuccessors().add(successor);
				successor.getPredecessors().add(task);
			}
		}
	}

	private Vertex findTask(int number) throws IOException
	{
		Vertex task = graph.findVertex(number);

		if (task == null || task == startVertex)
		{
			throw new IOException("Unknown task " + number + " in the " + CONSTRAINTS_SECTION + " section");
		}

		return task;
	}

	private void linkStartAndFinish()
	{
		for (Vertex task : graph.getVertices())
		{
			if (task == startVertex || task == finishVertex)
			{
				continue;
			}

			if (task.getPredecessors().isEmpty())
			{
				task.getPredecessors().add(startVertex);
				startVertex.getSuccessors().add(task);
			}

			if (task.getSuccessors().isEmpty())
			{
				task.getSuccessors().add(finishVertex);
				finishVertex.getPredecessors().add(task);
			}
		}
	}

	private void createEdges()
	{
		for (Vertex task : graph.getVertices())
		{
			for (Vertex successor : task.getSuccessors())
			{
				graph.addEdge(task, successor, task.getWeight());
			}
		}
	}
}
