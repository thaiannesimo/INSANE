/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.util.linearalgebra;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;

/**
 * A collection of mathematical utility functions
 * <p>
 * Copyright (c) 2008 Eric Eaton
 * <p>
 * This program is free software: you can redistribute it and/or modify it under
 * the terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 * <p>
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more
 * details.
 * <p>
 * You should have received a copy of the GNU General Public License along with
 * this program. If not, see http://www.gnu.org/licenses/.
 * 
 * @author Eric Eaton (EricEaton@umbc.edu) <br>
 *         University of Maryland Baltimore County
 * 
 * @version 0.1
 *
 *          Implements the reverse Cuthill-Mckee reordering algorithm.
 * 
 * @author Adapted by Ramon P Silva, 2014
 */
public class SymmRCM {

  /**
   * Runs the reverse Cuthill-McKee algorithm on the adjacency lists to provide
   * an efficient ordering of the vertices.
   * 
   * @param adjacencyLists
   *          a list of the adjacency lists of the graph
   * @param runTwiceForOptimalResult
   *          whether to run the algorithm twice to get the optimal result
   * @return a permutation of the vertices that is efficient for a sparse matrix
   */
  public int[] reverseCuthillMcKee(int[][] adjacencyLists, boolean runTwiceForOptimalResult) {

    // find a vertex with the smallest branching factor and start there
    int minBranchingFactor = Integer.MAX_VALUE;
    int minBranchingFactorVertex = -1;
    for (int v = 0; v < adjacencyLists.length; v++) {
      int branchingFactor = adjacencyLists[v].length;
      if (branchingFactor < minBranchingFactor) {
        minBranchingFactor = branchingFactor;
        minBranchingFactorVertex = v;
      }
    }

    // first run of RCM
    int[] permutation = reverseCuthillMcKee(adjacencyLists, minBranchingFactorVertex);

    if (!runTwiceForOptimalResult) {
      return permutation;
    }

    // second run of RCM, starting at optimal first vertex
    return reverseCuthillMcKee(adjacencyLists, permutation[0]);
  }

  /**
   * Runs the reverse Cuthill-McKee algorithm on the adjacency lists to provide
   * an efficient ordering of the vertices.
   * 
   * @param adjacencyLists
   *          a list of the adjacency lists of the graph
   * @param startingVertex
   *          the vertex to start in the ordering
   * @return a permutation of the vertices that is efficient for a sparse matrix
   */
  private static int[] reverseCuthillMcKee(int[][] adjacencyLists, int startingVertex) {

    // error check args
    if (startingVertex < 0 || startingVertex >= adjacencyLists.length) {
      throw new IllegalArgumentException("startingVertex must be in [0," + adjacencyLists.length + ").");
    }

    int numVertices = adjacencyLists.length;
    HashSet<Integer> unvisitedVertices = new HashSet<Integer>();

    // determine the branching factors of each vertex
    int[] branchingFactors = new int[numVertices];
    for (int v = 0; v < numVertices; v++) {
      branchingFactors[v] = adjacencyLists[v].length;
      unvisitedVertices.add(v);
    }

    ArrayList<Integer> ordering = new ArrayList<Integer>();

    // start at the given vertex
    ordering.add(startingVertex);
    unvisitedVertices.remove(startingVertex);

    int i = 0;
    // keep looping until all vertices have been explored
    while (ordering.size() < numVertices) {

      // if we've reached the end of one component of the graph, start
      // another
      if (i == ordering.size()) {
        // determine the lowest branching factor of the
        // unvisitedVertices
        int minBranchingFactor = Integer.MAX_VALUE;
        int minBranchingFactorVertex = -1;
        for (int v : unvisitedVertices) {
          if (branchingFactors[v] < minBranchingFactor) {
            minBranchingFactor = branchingFactors[v];
            minBranchingFactorVertex = v;
          }
        }
        // start again with that vertex
        ordering.add(minBranchingFactorVertex);
        unvisitedVertices.remove(minBranchingFactorVertex);
      }

      int currVertex = ordering.get(i++);

      // sort the neighbors in increasing order
      int[] neighborDegrees = new int[adjacencyLists[currVertex].length];
      for (int nIdx = 0; nIdx < adjacencyLists[currVertex].length; nIdx++) {
        int neighbor = adjacencyLists[currVertex][nIdx];
        neighborDegrees[nIdx] = branchingFactors[neighbor];
      }
      int[] neighborOrder = sortOrder(neighborDegrees);

      // append unvisited neighbors to the ordering
      for (int nIdx : neighborOrder) {
        int neighbor = adjacencyLists[currVertex][nIdx];
        if (unvisitedVertices.contains(neighbor)) {
          ordering.add(neighbor);
          unvisitedVertices.remove(neighbor);
        }
      }
    }

    // return the reverse ordering
    int[] permutation = new int[ordering.size()];
    i = ordering.size() - 1;
    for (int v : ordering) {
      permutation[i--] = v;
    }
    return permutation;
  }

  private static Random randGenerator = new Random(System.currentTimeMillis());

  /**
   * Retrieves the initialized random number generator. Use of this rand
   * generator allows an entire program to use a single rand generator.
   * 
   * @return the initialized random number generator.
   */
  public static Random getRandomGenerator() {
    return randGenerator;
  }

  /**
   * Initializes a random number generator with the given seed. Repeated calls
   * to this initialize function create a new random generator.
   * 
   * @param seed
   *          the seed for the random generator.
   */
  public static void initializeRandomGenerator(long seed) {
    randGenerator = new Random(seed);
  }

  /**
   * Gets a random number from a one dimensional Gaussian distribution with the
   * given mean and variance.
   * 
   * @param mean
   *          the mean of the Gaussian
   * @param stdev
   *          the standard deviation of the Gaussian
   * @return a random number from the specified distribution
   */
  public static double nextRandomGaussian(double mean, double stdev) {
    return nextRandomGaussian(getRandomGenerator(), mean, stdev);
  }

  /**
   * Gets a random number from a one dimensional Gaussian distribution with the
   * given mean and variance.
   * 
   * @param randGenerator
   *          the random generator.
   * @param mean
   *          the mean of the Gaussian
   * @param stdev
   *          the standard deviation of the Gaussian
   * @return a random number from the specified distribution
   */
  public static double nextRandomGaussian(Random randGenerator, double mean, double stdev) {
    return mean + stdev * randGenerator.nextGaussian();
  }

  /**
   * Sorts the given values and returns the order of the original indices.
   * 
   * @param values
   *          the values to sort
   * @return an array of the original indices of values reordered according to
   *         the sort.
   */
  @SuppressWarnings("rawtypes")
  public static int[] sortOrder(int[] values) {
    SortOrder[] array = new SortOrder[values.length];
    for (int i = 0; i < values.length; i++) {
      array[i] = new SortOrder<Integer>(values[i], i);
    }
    // randomize the array before sorting
    Collections.shuffle(Arrays.asList(array), getRandomGenerator());
    Arrays.sort(array);
    int[] order = new int[values.length];
    for (int i = 0; i < order.length; i++) {
      order[i] = array[i].getIndex();
    }
    return order;
  }

  /**
   * Sorts the given values and returns the order of the original indices.
   * 
   * @param values
   *          the values to sort
   * @return an array of the original indices of values reordered according to
   *         the sort.
   */
  @SuppressWarnings("rawtypes")
  public static int[] sortOrder(double[] values) {
    SortOrder[] array = new SortOrder[values.length];
    for (int i = 0; i < values.length; i++) {
      array[i] = new SortOrder<Double>(values[i], i);
    }
    // randomize the array before sorting
    Collections.shuffle(Arrays.asList(array), getRandomGenerator());
    Arrays.sort(array);
    int[] order = new int[values.length];
    for (int i = 0; i < order.length; i++) {
      order[i] = array[i].getIndex();
    }
    return order;
  }

  /**
   * Private class used by sortOrder.
   * 
   * @param <T>
   */
  static class SortOrder<T extends Comparable<T>> implements Comparable<SortOrder<T>> {
    private T mObject;
    private int mIndex;

    /**
     * Sort order.
     * 
     * @param o
     *          input array.
     * @param index
     *          to start with.
     */
    public SortOrder(T o, int index) {
      mObject = o;
      mIndex = index;
    }

    /**
     * .
     * 
     * @return m_object.
     */
    public T getObject() {
      return mObject;
    }

    /**
     * .
     * 
     * @return m_index.
     */
    public int getIndex() {
      return mIndex;
    }

    /**
     * Comparares this object to object o.
     * 
     * @param o
     *          ordering list.
     * @return index.
     */
    public int compareTo(SortOrder<T> o) {
      // if (!(o instanceof SortOrder))
      // throw new IllegalArgumentException("Incomparable types of
      // objects.");
      // return m_object.compareTo(((SortOrder)o).m_object);
      return mObject.compareTo(o.mObject);
    }
  }

}
