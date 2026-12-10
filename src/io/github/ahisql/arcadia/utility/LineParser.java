package io.github.ahisql.arcadia.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the integers of a line of an instance file.
 *
 * @author ahi
 */
public final class LineParser
{
	private static final Pattern INTEGER = Pattern.compile("-?\\d+");

	private LineParser()
	{
	}

	/**
	 * Returns every integer of the line, in order; any other text (labels, tabs, spaces) is skipped.
	 */
	public static int[] parseIntegers(String line)
	{
		List<Integer> values = new ArrayList<Integer>();
		Matcher matcher = INTEGER.matcher(line);

		while (matcher.find())
		{
			values.add(Integer.parseInt(matcher.group()));
		}

		int[] result = new int[values.size()];
		for (int i = 0; i < result.length; i++)
		{
			result[i] = values.get(i);
		}

		return result;
	}

	/**
	 * Returns the first integer of the line, for header lines such as {@code NB_NODES 5}.
	 *
	 * @throws IllegalArgumentException if the line holds no integer
	 */
	public static int parseFirstInteger(String line)
	{
		int[] values = parseIntegers(line);

		if (values.length == 0)
		{
			throw new IllegalArgumentException("No number found in line: " + line);
		}

		return values[0];
	}
}
