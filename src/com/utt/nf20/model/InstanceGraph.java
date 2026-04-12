package com.utt.nf20.model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Graph created from an instance file.
 *
 * @author HALOUI Amine (ahi)
 * @author JALOUZET Jeremie
 * @author XU Jiahuan
 */
public class InstanceGraph
{
	private File file = null;
	private int numberOfNodes = 0;
	private int numberOfArcs = 0;
	private int[][] adjacencyMatrix = null;
	int cursor = 0;
	public static final int INFINITE_COST = 999999999;

	public InstanceGraph(File file) throws FileNotFoundException, IOException
	{
		this.file = file;
		loadInformationFromFile();
	}

	private int convertStringIntoInteger(String line)
	{
		String stringOnlyWithNumbers = "";
		for (int i = 0; i < line.length(); i++)
		{
			if (Character.isDigit(line.charAt(i)) || line.charAt(i) == '-')
			{
				stringOnlyWithNumbers += line.charAt(i);
			}
		}
		return Integer.parseInt(stringOnlyWithNumbers);
	}

	private void moveCursorToNextNumber(String line)
	{
		boolean stop = false;
		while (!stop && cursor < line.length())
		{
			if (Character.isDigit(line.charAt(cursor)) || line.charAt(cursor) == '-')
			{
				stop = true;
			}
			else
			{
				cursor++;
			}
		}
	}

	private String getAttributeValueFromString(String line)
	{
		String value = "";
		boolean stop = false;
		while (!stop && cursor < line.length())
		{
			if (Character.isDigit(line.charAt(cursor)) || line.charAt(cursor) == '-')
			{
				value += line.charAt(cursor);
			}
			else
			{
				stop = true;
			}
			cursor++;
		}
		return value;
	}

	private void addEdge(String line)
	{
		cursor = 0;

		int origin = Integer.parseInt(getAttributeValueFromString(line));
		moveCursorToNextNumber(line);

		int destination = Integer.parseInt(getAttributeValueFromString(line));
		moveCursorToNextNumber(line);

		int cost = Integer.parseInt(getAttributeValueFromString(line));

		if (cost != 0)
		{
			adjacencyMatrix[origin][destination] = cost;
		}
	}

	public int getNumberOfNodes()
	{
		return numberOfNodes;
	}

	public int getNumberOfArcs()
	{
		return numberOfArcs;
	}

	public int[][] getAdjacencyMatrix()
	{
		return adjacencyMatrix;
	}

	private void loadInformationFromFile() throws FileNotFoundException, IOException
	{
		BufferedReader fileReader = new BufferedReader(new FileReader(file));
		String line;
		while ((line = fileReader.readLine()) != null)
		{
			if (line.startsWith("NB_NODES"))
			{
				String value = line.substring("NB_NODES".length());
				numberOfNodes = convertStringIntoInteger(value);
			}
			else if (line.startsWith("NB_ARCS"))
			{
				String value = line.substring("NB_ARCS".length());
				numberOfArcs = convertStringIntoInteger(value);
			}
			else if (line.startsWith("LIST_OF_ARCS"))
			{
				line = fileReader.readLine();

				adjacencyMatrix = new int[numberOfNodes][numberOfNodes];
				for (int i = 0; i < adjacencyMatrix.length; i++)
				{
					for (int j = 0; j < adjacencyMatrix[i].length; j++)
					{
						adjacencyMatrix[i][j] = INFINITE_COST;
					}
				}

				while (!line.startsWith("END"))
				{
					addEdge(line);
					line = fileReader.readLine();
				}
			}
		}
		fileReader.close();
	}

	public int[] runBellmanAlgorithm(int initialNode)
	{
		int[] minimalCosts = new int[numberOfNodes];
		for (int i = 0; i < numberOfNodes; i++)
		{
			minimalCosts[i] = INFINITE_COST;
		}
		minimalCosts[initialNode] = 0;
		boolean found;
		do
		{
			found = false;
			for (int y = 0; y < minimalCosts.length; y++)
			{
				int[] predecessors = findPredecessors(y);
				for (int i = 0; i < predecessors.length; i++)
				{
					int x = predecessors[i];
					if (minimalCosts[x] + adjacencyMatrix[x][y] < minimalCosts[y])
					{
						minimalCosts[y] = minimalCosts[x] + adjacencyMatrix[x][y];
						found = true;
					}
				}
			}
		}
		while (found);
		return minimalCosts;
	}

	public int[] runDijkstraAlgorithm(int initialNode)
	{
		int[] minimalCosts = new int[numberOfNodes];
		boolean[] visitedNodes = new boolean[numberOfNodes];
		for (int i = 0; i < numberOfNodes; i++)
		{
			minimalCosts[i] = INFINITE_COST;
			visitedNodes[i] = false;
		}
		minimalCosts[initialNode] = 0;
		int min = INFINITE_COST;
		int x = 0;
		int y = 0;

		for (int k = 0; k < numberOfNodes; k++)
		{
			min = INFINITE_COST;
			for (y = 0; y < numberOfNodes; y++)
			{
				if (!visitedNodes[y] && minimalCosts[y] < min)
				{
					x = y;
					min = minimalCosts[y];
				}
			}
			visitedNodes[x] = true;
			int[] successors = findSuccessors(x);
			for (int i = 0; i < successors.length; i++)
			{
				y = successors[i];
				if (min + adjacencyMatrix[x][y] < minimalCosts[y])
				{
					minimalCosts[y] = min + adjacencyMatrix[x][y];
				}
			}
		}
		return minimalCosts;
	}

	private int[] findPredecessors(int node)
	{
		ArrayList<Integer> predecessors = new ArrayList<Integer>();
		for (int i = 0; i < adjacencyMatrix.length; i++)
		{
			if (adjacencyMatrix[i][node] != INFINITE_COST)
			{
				predecessors.add(i);
			}
		}
		return copyListIntoArray(predecessors);
	}

	private int[] findSuccessors(int node)
	{
		ArrayList<Integer> successors = new ArrayList<Integer>();
		for (int i = 0; i < adjacencyMatrix.length; i++)
		{
			if (adjacencyMatrix[node][i] != INFINITE_COST)
			{
				successors.add(i);
			}
		}
		return copyListIntoArray(successors);
	}

	private int[] copyListIntoArray(ArrayList<Integer> values)
	{
		int[] array = new int[values.size()];
		for (int i = 0; i < array.length; i++)
		{
			array[i] = values.get(i);
		}
		return array;
	}
}
