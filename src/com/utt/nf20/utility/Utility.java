package com.utt.nf20.utility;

import com.utt.nf20.graph.Vertex;
import java.util.ArrayList;

/**
 * Utility helpers shared by the legacy graph code.
 *
 * @author ahi
 */
public class Utility
{
	public static Vertex find(ArrayList<Vertex> vertices, int searchedVertexNumber)
	{
		Vertex foundVertex = null;

		for (Vertex scannedVertex : vertices)
		{
			if (scannedVertex.getVertexNumber() == searchedVertexNumber)
			{
				foundVertex = scannedVertex;
			}
		}

		return foundVertex;
	}
}
