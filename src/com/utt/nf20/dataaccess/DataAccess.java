package com.utt.nf20.dataaccess;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.collections.map.MultiValueMap;

/**
 * Loads graph data from a shortest-path instance file.
 *
 * @author ahi
 */
public class DataAccess
{
	private int cursor = 0;
	private final ArrayList<Integer> costs = new ArrayList<Integer>();
	private final ArrayList<Integer> vertexNumbers = new ArrayList<Integer>();
	private final MultiValueMap neighborsByVertex = new MultiValueMap();

	public int convertStringIntoInteger(String line)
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

	public String getAttributeValueFromString(String line)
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

	public void addEdge(String line)
	{
		cursor = 0;

		int origin = Integer.parseInt(getAttributeValueFromString(line));
		moveCursorToNextNumber(line);

		int destination = Integer.parseInt(getAttributeValueFromString(line));
		moveCursorToNextNumber(line);

		int cost = Integer.parseInt(getAttributeValueFromString(line));
		costs.add(cost);

		if (!vertexNumbers.contains(origin))
		{
			vertexNumbers.add(origin);
		}

		neighborsByVertex.put(origin, destination);
	}

	public String loadInformationFromFile()
	{
		BufferedReader fileReader = null;
		String line;
		String nodeCount = null;

		try
		{
			fileReader = new BufferedReader(new FileReader("C:\\Users\\dod\\Desktop\\NF20\\inst_v1000_s1.dat"));
		}
		catch (FileNotFoundException ex)
		{
			Logger.getLogger(DataAccess.class.getName()).log(Level.SEVERE, null, ex);
		}

		if (fileReader == null)
		{
			return null;
		}

		try
		{
			while ((line = fileReader.readLine()) != null)
			{
				if (line.startsWith("NB_NODES"))
				{
					nodeCount = line.substring("NB_NODES".length());
				}
				else if (line.startsWith("LIST_OF_ARCS"))
				{
					while ((line = fileReader.readLine()) != null && !line.equals("END"))
					{
						addEdge(line);
					}
				}
			}
			fileReader.close();
		}
		catch (IOException ex)
		{
			Logger.getLogger(DataAccess.class.getName()).log(Level.SEVERE, null, ex);
		}

		return nodeCount;
	}

	public ArrayList<Integer> getCosts()
	{
		return costs;
	}

	public ArrayList<Integer> getVertexNumbers()
	{
		return vertexNumbers;
	}

	public MultiValueMap getNeighborsByVertex()
	{
		return neighborsByVertex;
	}
}
