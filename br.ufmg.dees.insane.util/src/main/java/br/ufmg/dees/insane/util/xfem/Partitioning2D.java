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

package br.ufmg.dees.insane.util.xfem;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

/*
 *                              T W O - D I M E N S I O N A L
 *                              -----------------------------
 *      F I N I T E   E L E M E N T   P A R T I T I O N I N G   B Y   A   S E G M E N T
 *      -------------------------------------------------------------------------------
 *
 *                         N. Sukumar, University of California, Davis
 *
 *                                   C + +   C O D E
 *                                   ---------------
 *
 * Purpose 
 * =======
 * Partition a 2-dimensional finite element (triangle or quadrilateral) by a segment that
 * is given by a point on it and its bi-normal (m) [t x m is a vector in the z-direction,
 * where t is the tangent vector of the segment].  The nodal connectivities of the finite
 * element are stored in counter-clockwise orientation (ccw). The finite element is 
 * partitioned into 3-noded triangular elements on either side of the segment. Degenerate 
 * cases are handled using a tolerance in the partitioning algorithm. This function is used
 * in the application of the eXtended Finite Element Method (X-FEM) to crack modeling in
 * 2-dimensions. A paper, which describes the partitioning algorithm can be found at
 * http://dilbert.engr.ucdavis.edu/~suku/xfem/papers/xfem_cracks3d.pdf
 *
 * Author
 * ======
 * N. Sukumar, University of California, Davis
 * E-mail: n-sukumar@ucdavis.edu
 * First version: June 1999; Updated: August 2003
 *
 * Reference
 * =========
 * N. Sukumar, `Element partitioning code in 2-d and 3-d for the extended finite
 * element method,' Available from http://dilbert.engr.ucdavis.edu/~suku/xfem, 2000
 * 
 * Algorithm
 * =========
 * A short description of the algorithm follows. The orientation of the nodes of the finite
 * element are first set (ABOVE = +1, BELOW = -1, or ON = 0) using the segment (GxElement_c)
 * that partitions the element. Partitioning is carried out if and only if there exists two 
 * nodes with orientation = 1 and orientation = -1 in the connectivity. A loop over the edges 
 * of the finite element is carried out, and if there is an intersection for an edge, the 
 * point of intersection is computed and added to the node and face list. The orientation of 
 * the point of intersection is +10 if the orientation of the first point of the edge is 1, 
 * and -10 if the orientation of the first point is -1. This updates the edge lists of the 
 * finite element. Now, using the edge lists of the finite element, two new edge lists for the 
 * surfaces ABOVE and BELOW the (crack) segment are created.  The two edges (upper and lower) 
 * that correspond to the (crack) segment are also created such that ccw orientation of the 
 * nodes is preserved. The centroid of the two domains is evaluated with orientation = 1000 
 * for the ABOVE surface and orientation = -1000 for BELOW surface. A loop over the two edge
 * lists is performed and using the centroid for each surface, the partitioned elements are 
 * obtained
 */

//Partitioning a 2D element that is cut by a (crack) segment into sub-elements (triangles) 
//for the purpose of numerical integration
/**
 * @author Kelson Wolff
 * 
 */
public class Partitioning2D implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  public static final double TOLERANCE = 1.0e-5;

  private double pointX;

  private double pointY;

  private double pointZ;

  private List<List<String>> subElementsConnectAboveCrack;

  private List<List<String>> subElementsConnectBelowCrack;

  private List<List<double[]>> subElementsCoordsAboveCrack;

  private List<List<double[]>> subElementsCoordsBelowCrack;

  private boolean partitioned;

  /**
   * The constructor of this class.
   * 
   * @param nodIncid
   *          string[]
   * @param nodCoords
   *          double[][]
   * @param facIncid
   *          string[][]
   * @param nNodes
   *          int
   * @param nFaces
   *          int
   * @param nNodesFace
   *          int
   * @param point
   *          double
   * @param normal
   *          double.
   */
  public Partitioning2D(String[] nodIncid, double[][] nodCoords, String[][] facIncid, int nNodes, int nFaces,
      int nNodesFace, double[] point, double[] normal) {
    int nbNodes = nNodes; // no of nodes for the (XFEMElement) element

    int nbFaces = nFaces; // no of faces (edges) of the XFEMElement

    int nbNodesFace = nNodesFace; // no of nodes for a face (edge) of the
                                  // XFEMElement

    int maxNodeId = nNodes; // max node Id

    Map<String, Integer> connect = new HashMap<String, Integer>(); // vector to
                                                                   // store the
                                                                   // element
                                                                   // connectivity
    List<String> connectMirror = new ArrayList<String>();

    // map definition, typedef, and const iterators for face ID to face
    // connectivity
    List<String[]> face = new ArrayList<String[]>();
    ListIterator<String[]> itF;

    String[] facenodes = new String[nbNodesFace]; // nodal connectivity for the
                                                  // face

    // map, typedef and const iterators for node ID to nodal coordinates
    List<double[]> coord = new ArrayList<double[]>();
    ListIterator<double[]> itC;

    // map definition, const iterators, and typedef for insertion for node ID to
    // orientation
    List<String> abo = new ArrayList<String>();
    ListIterator<String> itO;

    // segment is given by its bi-normal m and a POINT p
    double[] p = point;
    double[] m = normal;

    // Initializations

    int i, j, k;
    double[] xyz = new double[3];
    double[] xyzvec = new double[3];
    String[] elemconnect = new String[nbNodes];
    String[][] v = new String[nbFaces][nbNodesFace];

    // node Id to nodal coordinates map & node Id to nodal coordinates map
    for (i = 0; i < nbNodes; i++) {
      xyz[0] = nodCoords[i][0];
      xyz[1] = nodCoords[i][1];
      xyz[2] = nodCoords[i][2];
      double[] xyzAux = new double[3];
      xyzAux[0] = xyz[0];
      xyzAux[1] = xyz[1];
      xyzAux[2] = xyz[2];
      coord.add(xyzAux);
      elemconnect[i] = nodIncid[i];
    }

    for (i = 0; i < nbFaces; i++) {
      for (j = 0; j < nbNodesFace; j++) {
        v[i][j] = facIncid[i][j];
      }
    }

    // element connectivity
    for (i = 0; i < nbNodes; ++i) {
      connect.put(elemconnect[i], i);
      connectMirror.add(elemconnect[i]);
    }

    // face connectivity
    for (i = 0; i < nbFaces; ++i) {
      for (j = 0; j < nbNodesFace; ++j) {
        facenodes[j] = v[i][j];
      }
      String[] facenodesAux = new String[nbNodesFace];
      for (k = 0; k < nbNodesFace; ++k) {
        facenodesAux[k] = facenodes[k];
      }
      face.add(facenodesAux);
    }

    // set the node Id to orientation map: if the node is above the crack
    // (GxElement_c) segment,
    // orientation = 1, if the node is below the crack (GxElement_c) segment,
    // orientation = -1,
    // and if the node is on the crack (GxElement_c) segment, orientation = 0

    double px, py, pz;
    String orient;

    itC = coord.listIterator();
    while (itC.hasNext()) {
      xyzvec = (double[]) itC.next();
      px = xyzvec[0];
      py = xyzvec[1];
      pz = xyzvec[2];
      orient = this.onAboveOrBelow(px, py, pz, p, m);
      abo.add((String) orient);
    }

    // check that the nodal orientation of at least two nodes is +1 and -1 in
    // the connectivity
    // list of the finite element; if not, then the crack line does not cut the
    // element or is
    // along an element edge. In either case, no partitioning of the elements
    // into sub-elements
    // is required

    boolean partition = false;
    boolean nodeAbove = false;
    boolean nodeBelow = false;
    String orientation;
    itO = abo.listIterator();
    while (itO.hasNext()) {
      orientation = (String) itO.next();
      if (orientation.equals("below")) {
        nodeBelow = true;
      }
      if (orientation.equals("above")) {
        nodeAbove = true;
      }
    }
    if (nodeBelow && nodeAbove) {
      partition = true;
    }

    // if partition = true, at least one edge is cut by the (crack) segment; if
    // not, then
    // no partitioning of the element is required and hence the function returns

    if (!partition) {
      System.out.println("\nELEMENT PARTIONING NOT REQUIRED\n");
      this.setPartitioned(false);
      // return 1;
    } else {
      this.setPartitioned(true);
      // loop over the edges to check edges that are cut by the (crack) segment

      boolean intersect;
      boolean isCut;
      String orient1, orient2;
      double p1x, p1y, p1z, p2x, p2y, p2z;

      List<String> nodesPoints = new ArrayList<String>();
      List<String[]> newFaceConn = new ArrayList<String[]>();
      ListIterator<String[]> itN = newFaceConn.listIterator();
      int counter = 1;
      int connVectorSize = 0;

      itF = face.listIterator();
      while (itF.hasNext()) {
        isCut = false;
        String[] edgenodes = new String[nbNodesFace];
        edgenodes = (String[]) itF.next();
        // (nbNodesFace) nodes per face/edge in 2D
        String initiFaceNode = edgenodes[0];
        String finalFaceNode = edgenodes[nbNodesFace - 1];
        orient1 = (String) abo.get(((Integer) connect.get(initiFaceNode)).intValue());
        orient2 = (String) abo.get(((Integer) connect.get(finalFaceNode)).intValue());
        if ((orient1.equals("below") && orient2.equals("above"))
            || (orient1.equals("above") && orient2.equals("below"))) {
          isCut = true;
        }

        // for edges cut by the crack, find the intersection point

        if (isCut) {

          pointX = 0.0;
          pointY = 0.0;
          pointZ = 0.0;

          double[] xyzvec1 = (double[]) coord.get(((Integer) connect.get(initiFaceNode)).intValue());
          p1x = xyzvec1[0];
          p1y = xyzvec1[1];
          p1z = xyzvec1[2];
          double[] xyzvec2 = (double[]) coord.get(((Integer) connect.get(finalFaceNode)).intValue());
          p2x = xyzvec2[0];
          p2y = xyzvec2[1];
          p2z = xyzvec2[2];

          // pointX, pointY and pointZ are the coordinates of the intersection
          // point

          intersect = lineIntersection(p1x, p1y, p1z, p2x, p2y, p2z, p, m);
          if (!intersect) {
            assert false;
          }

          double[] xyzvec3 = new double[3];
          xyzvec3[0] = pointX;
          xyzvec3[1] = pointY;
          xyzvec3[2] = pointZ;

          // insert the new point in the node/point orientation map: if the
          // first node in
          // the
          // connectivity for the point is above the crack segment, insert +10
          // for the
          // orientation
          // and if the first node in the connectivity is below the crack plane,
          // insert
          // -10 for the orientation

          if (orient1.equals("below")) {
            orient = "belowEdge";
          } else {
            orient = "aboveEdge";
          }
          String orientAux = new String();
          orientAux = orient;
          abo.add(orientAux);

          // insert the new point coordinates in the node-coordinates map

          double[] xyzvectorAux = new double[3];
          xyzvectorAux[0] = xyzvec3[0];
          xyzvectorAux[1] = xyzvec3[1];
          xyzvectorAux[2] = xyzvec3[2];
          coord.add(xyzvectorAux);

          // insert previous node and the point (ID is maxNodeId) in the NEW
          // connectivity
          // list

          String newNodeLabel = new String();
          newNodeLabel = "intersection ".concat(String.valueOf((int) counter));
          counter++;
          nodesPoints.add(initiFaceNode);
          nodesPoints.add(newNodeLabel);
          nodesPoints.add(finalFaceNode);
          connVectorSize = 3;

          connectMirror.add(newNodeLabel);
          connect.put(newNodeLabel, maxNodeId);
          maxNodeId++;
        } else {
          // copy the edge to the new edge (no intersections)
          nodesPoints.add(initiFaceNode);
          nodesPoints.add(finalFaceNode);
          connVectorSize = 2;
        }
        String[] newEdgeNodes = new String[connVectorSize];
        for (i = 0; i < newEdgeNodes.length; i++) {
          newEdgeNodes[i] = nodesPoints.get(i);
        }
        newFaceConn.add(newEdgeNodes); // itF->face ID
        nodesPoints.clear();
      }

      // create the face connectivity for the nodes/points above and below the
      // crack segment

      List<String[]> faceAboveCrack = new ArrayList<String[]>();
      List<String[]> faceBelowCrack = new ArrayList<String[]>();

      List<String> above = new ArrayList<String>();
      List<String> below = new ArrayList<String>();

      itN = newFaceConn.listIterator();
      while (itN.hasNext()) {
        String[] actualFaceConnect = (String[]) itN.next();
        for (i = 0; i < actualFaceConnect.length; i++) {
          String orientationN = (String) abo.get(((Integer) connect.get(actualFaceConnect[i])).intValue());
          if (orientationN.equals("below") || orientationN.equals("on") || orientationN.equals("belowEdge")
              || orientationN.equals("aboveEdge")) {
            // node/point of the edge is below the (crack) segment
            String belowNode = new String();
            belowNode = actualFaceConnect[i];
            below.add(belowNode);
          }
          if (orientationN.equals("above") || orientationN.equals("on") || orientationN.equals("belowEdge")
              || orientationN.equals("aboveEdge")) {
            // node/point of the edge is above the (crack) segment
            String aboveNode = new String();
            aboveNode = actualFaceConnect[i];
            above.add(aboveNode);
          }
        }

        if (below.size() == 2) {
          String[] faceBelow = new String[below.size()];
          for (i = 0; i < faceBelow.length; i++) {
            faceBelow[i] = below.get(i);
          }
          faceBelowCrack.add(faceBelow);
        }
        if (above.size() == 2) {
          String[] faceAbove = new String[above.size()];
          for (i = 0; i < faceAbove.length; i++) {
            faceAbove[i] = above.get(i);
          }
          faceAboveCrack.add(faceAbove);
        }

        below.clear();
        above.clear();
      }

      // creating the face ID and the connectivity map for the nodes/points on
      // the
      // (crack) segment for the top and bottom edges

      List<String> unsorted = new ArrayList<String>();
      double[] vec1 = new double[3];
      double[] vec2 = new double[3];

      itO = abo.listIterator();
      counter = 0;

      while (itO.hasNext()) {
        String orientationN = (String) itO.next();
        if (orientationN.equals("on") || orientationN.equals("belowEdge") || orientationN.equals("aboveEdge")) {
          unsorted.add(connectMirror.get(counter));
        }
        counter++;
      }

      if (unsorted.size() != 2) {
        assert false; // *ONLY* two points on the (crack) segment
      }

      vec1 = (double[]) coord.get((Integer) connect.get(unsorted.get(0)));
      vec2 = (double[]) coord.get((Integer) connect.get(unsorted.get(1)));
      xyz[0] = -(vec2[1] - vec1[1]);
      xyz[1] = vec2[0] - vec1[0];
      xyz[2] = 0.0;

      // sort the nodes on the OnAbove surface of the crack so that the
      // connectivity is
      // correct -> a ccw connectivity results in a +ve sense; for the OnBelow
      // surface too
      // ccw connectivity results in a positive sense

      if (vecdotvec(xyz, m) > 0.0) { // keep the same order of the nodes
        above.add((String) unsorted.get(0));
        above.add((String) unsorted.get(1));
      } else { // switch the order of the nodes
        above.add((String) unsorted.get(1));
        above.add((String) unsorted.get(0));
      }

      // ccw connectivity for the OnBelow surface
      below.add(above.get(1));
      below.add(above.get(0));

      // create the edge OnAbove using the sorted points from vector above
      String[] unsortedFaceA = new String[above.size()];
      for (i = 0; i < unsortedFaceA.length; i++) {
        unsortedFaceA[i] = above.get(i);
      }
      faceAboveCrack.add(unsortedFaceA);
      above.clear();

      // create the edge OnBelow using the sorted points from vector below

      // maxFaceId is updated in the case for OnAbove
      String[] unsortedFaceB = new String[below.size()];
      for (i = 0; i < unsortedFaceB.length; i++) {
        unsortedFaceB[i] = below.get(i);
      }
      faceBelowCrack.add(unsortedFaceB);
      below.clear();

      // create the centroid of the coordinates of the points/nodes below and
      // above
      // the crack segment - the element is partitioned into triangles above and
      // below the crack segment

      double[] belowCentroid = new double[3];
      double[] aboveCentroid = new double[3];
      for (i = 0; i < 3; i++) {
        belowCentroid[i] = 0.0;
        aboveCentroid[i] = 0.0;
      }

      List<String> centroidConnect = new ArrayList<String>();
      itN = newFaceConn.listIterator();
      counter = 0;
      while (itN.hasNext()) {
        String[] cnn = (String[]) itN.next();
        for (i = 0; i < cnn.length; i++) {
          String nds = new String();
          nds = cnn[i];
          centroidConnect.add(nds);
        }
      }

      itO = abo.listIterator();
      int nbabove = 0;
      int nbbelow = 0;
      counter = 0;
      while (itO.hasNext()) {
        String ori = (String) itO.next();
        double[] xyzVector = new double[3];
        xyzVector = (double[]) coord.get(counter);
        String nodeCon = connectMirror.get(counter);
        if (centroidConnect.contains(nodeCon)) {
          if (ori.equals("below") || ori.equals("on") || ori.equals("belowEdge") || ori.equals("aboveEdge")) {
            for (i = 0, nbbelow++; i < 3; i++) {
              belowCentroid[i] += xyzVector[i];
            }
          }
          if (ori.equals("above") || ori.equals("on") || ori.equals("aboveEdge") || ori.equals("belowEdge")) {
            for (i = 0, nbabove++; i < 3; i++) {
              aboveCentroid[i] += xyzVector[i];
            }
          }
        }
        counter++;
      }

      for (i = 0; i < 3; ++i) {
        belowCentroid[i] /= (double) nbbelow;
        aboveCentroid[i] /= (double) nbabove;
      }

      // insert centroid into the coordinates and orientation maps (orientation
      // +1000 and
      // -1000
      // for points associated to the element area above and below the crack
      // segment,
      // respectively)

      String aboveAreaPoint = "above_Centroid";
      connectMirror.add(aboveAreaPoint);
      connect.put(aboveAreaPoint, maxNodeId);

      orient = "aboveArea";
      abo.add(orient);

      coord.add(aboveCentroid);

      maxNodeId++;

      String belowAreaPoint = "below_Centroid";
      connectMirror.add(belowAreaPoint);
      connect.put(belowAreaPoint, maxNodeId);

      orient = "belowArea";
      abo.add(orient);

      coord.add(belowCentroid);

      // construct triangles (sub-elements)
      // map SubElements contains the element IDs and their connectivities; all
      // sub-elements
      // that are a partition of the IxElement_c are contained in the map

      subElementsConnectAboveCrack = new ArrayList<List<String>>();
      subElementsCoordsAboveCrack = new ArrayList<List<double[]>>();
      subElementsConnectBelowCrack = new ArrayList<List<String>>();
      subElementsCoordsBelowCrack = new ArrayList<List<double[]>>();

      List<String> connvec = new ArrayList<String>();
      List<double[]> coorvec = new ArrayList<double[]>();

      ListIterator<String[]> itFAC = faceAboveCrack.listIterator();
      while (itFAC.hasNext()) {
        String[] actualNewConnA = new String[2];
        actualNewConnA = (String[]) itFAC.next();
        String[] subconnA = new String[3];
        subconnA[0] = actualNewConnA[0];
        subconnA[1] = actualNewConnA[1];
        subconnA[2] = aboveAreaPoint;
        for (i = 0; i < 3; i++) {
          double[] subcoorA = new double[3];
          subcoorA = (double[]) coord.get(((Integer) connect.get(subconnA[i])).intValue());
          coorvec.add(subcoorA);
          connvec.add(subconnA[i]);
        }
        List<String> connvecAbove = new ArrayList<String>();
        connvecAbove.addAll(connvec);
        List<double[]> coorvecAbove = new ArrayList<double[]>();
        coorvecAbove.addAll(coorvec);
        subElementsConnectAboveCrack.add(connvecAbove);
        subElementsCoordsAboveCrack.add(coorvecAbove);
        connvec.clear();
        coorvec.clear();
      }

      ListIterator<String[]> itFBC = faceBelowCrack.listIterator();
      while (itFBC.hasNext()) {
        String[] actualNewConnB = new String[2];
        actualNewConnB = (String[]) itFBC.next();
        String[] subconnB = new String[3];
        subconnB[0] = actualNewConnB[0];
        subconnB[1] = actualNewConnB[1];
        subconnB[2] = belowAreaPoint;
        for (i = 0; i < 3; i++) {
          double[] subcoorB = new double[3];
          subcoorB = (double[]) coord.get(((Integer) connect.get(subconnB[i])).intValue());
          coorvec.add(subcoorB);
          connvec.add(subconnB[i]);
        }
        List<String> connvecBelow = new ArrayList<String>();
        connvecBelow.addAll(connvec);
        List<double[]> coorvecBelow = new ArrayList<double[]>();
        coorvecBelow.addAll(coorvec);
        subElementsConnectBelowCrack.add(connvecBelow);
        subElementsCoordsBelowCrack.add(coorvecBelow);
        connvec.clear();
        coorvec.clear();
      }
    }

  } // end of constructor class

  //
  // Functions
  // =========

  // dot product of two vectors
  // double vecdotvec(double vec1[3], double vec2[3]);
  //
  /**
   * @param vec1
   *          double[]
   * @param vec2
   *          double[]
   * @return dot product
   */
  protected double vecdotvec(double[] vec1, double[] vec2) {
    double res = 0.0;
    for (int k = 0; k < 3; k++) {
      res += vec1[k] * vec2[k];
    }
    return res;
  }

  // tests if a point is ON, ABOVE, or BELOW the given segment
  // int OnAboveOrBelow(double px, double py, double pz, double p[3], double
  // m[3]);
  //
  /**
   * @param px
   *          double
   * @param py
   *          double
   * @param pz
   *          double
   * @param p
   *          double[]
   * @param m
   *          double[]
   * @return String
   */
  protected String onAboveOrBelow(double px, double py, double pz, double[] p, double[] m) {
    // line equation in 2-D and that of the plane in 3-D
    double planeEq = m[0] * (px - p[0]) + m[1] * (py - p[1]) + m[2] * (pz - p[2]);

    if (Math.abs(planeEq) <= TOLERANCE) {
      return "on";
    } else if (planeEq > TOLERANCE) {
      return "above";
    } else {
      return "below";
    }
  }

  // determines the intersection of the given segment with the line joining p1
  // to p2
  // int LineIntersection(double p1x, double p1y, double p1z,
  // double p2x, double p2y, double p2z,
  // double& px, double& py, double& pz,
  // double p0[3], double m[3]);
  //
  /**
   * @param p1x
   *          double
   * @param p1y
   *          double
   * @param p1z
   *          double
   * @param p2x
   *          double
   * @param p2y
   *          double
   * @param p2z
   *          double
   * @param p0
   *          double[]
   * @param m
   *          double~[]
   * @return true or false
   */
  protected boolean lineIntersection(double p1x, double p1y, double p1z, double p2x, double p2y, double p2z,
      double[] p0, double[] m) {

    // point of intersection of a line (p1,p2) and a GxElement_c
    // parametric representation of a line: p1 + t*(p2 - p1), where t = [0,1] if
    // there is an intersection

    double denominator = m[0] * (p1x - p2x) + m[1] * (p1y - p2y) + m[2] * (p1z - p2z);

    if (Math.abs(denominator) < TOLERANCE) {
      System.out.println("\n Error: Line is either parallel to the plane or lies in the plane\n");
      assert false;
    }

    double t = (m[0] * (p1x - p0[0]) + m[1] * (p1y - p0[1]) + m[2] * (p1z - p0[2])) / denominator;

    if (t < 0.0 || t > 1.0) {
      return false;
    } else {
      pointX = p1x + t * (p2x - p1x);
      pointY = p1y + t * (p2y - p1y);
      pointZ = p1z + t * (p2z - p1z);
    }
    return true;
  }

  /**
   * @return Returns the subElementsConnectAboveCrack.
   */
  public List<List<String>> getSubElementsConnectAboveCrack() {
    return subElementsConnectAboveCrack;
  }

  /**
   * @return Returns the subElementsConnectBelowCrack.
   */
  public List<List<String>> getSubElementsConnectBelowCrack() {
    return subElementsConnectBelowCrack;
  }

  /**
   * @return Returns the subElementsCoordsAboveCrack.
   */
  public List<List<double[]>> getSubElementsCoordsAboveCrack() {
    return subElementsCoordsAboveCrack;
  }

  /**
   * @return Returns the subElementsCoordsBelowCrack.
   */
  public List<List<double[]>> getSubElementsCoordsBelowCrack() {
    return subElementsCoordsBelowCrack;
  }

  /**
   * (non-Javadoc).
   * 
   * @see java.lang.Object#toString()
   * @return string
   */
  public String toString() {

    DecimalFormat form = new DecimalFormat("0.00E00");

    String result = "";

    List<List<String>> sECnAC = this.getSubElementsConnectAboveCrack();
    ListIterator<List<String>> itCnAC = sECnAC.listIterator();

    List<List<String>> sECnBC = this.getSubElementsConnectBelowCrack();
    ListIterator<List<String>> itCnBC = sECnBC.listIterator();

    List<List<double[]>> sECoAC = this.getSubElementsCoordsAboveCrack();
    ListIterator<List<double[]>> itCoAC = sECoAC.listIterator();

    List<List<double[]>> sECoBC = this.getSubElementsCoordsBelowCrack();
    ListIterator<List<double[]>> itCoBC = sECoBC.listIterator();

    int count = 0;

    result += "\n        PARTITIONED  ELEMENT          \n\n";
    result += "\n      SUBELEMENTS ABOVE CRACK         \n\n";
    while (itCnAC.hasNext()) {
      count++;
      List<String> cnac = itCnAC.next();
      List<double[]> coac = itCoAC.next();
      ListIterator<String> subItcnac = cnac.listIterator();
      ListIterator<double[]> subItcoac = coac.listIterator();
      result += "\n              SUBELEMENT " + count + "              \n\n";
      while (subItcnac.hasNext()) {
        String subcnac = (String) subItcnac.next();
        double[] subcoac = (double[]) subItcoac.next();
        result += "  " + subcnac + "  ";
        for (int i = 0; i < 3; i++) {
          result += "  " + form.format(subcoac[i]);
        }
        result += "\n";
      }
      result += "\n";
    }
    count = 0;

    result += "\n      SUBELEMENTS BELOW CRACK         \n\n";
    while (itCnBC.hasNext()) {
      count++;
      List<String> cnbc = itCnBC.next();
      List<double[]> cobc = itCoBC.next();
      ListIterator<String> subItcnbc = cnbc.listIterator();
      ListIterator<double[]> subItcobc = cobc.listIterator();
      result += "\n              SUBELEMENT " + count + "              \n\n";
      while (subItcnbc.hasNext()) {
        String subcnbc = (String) subItcnbc.next();
        double[] subcobc = (double[]) subItcobc.next();
        result += "  " + subcnbc + "  ";
        for (int i = 0; i < 3; i++) {
          result += "  " + form.format(subcobc[i]);
        }
        result += "\n";
      }
      result += "\n";
    }

    return result;
  }

  /**
   * @return the partitioned
   */
  public boolean isPartitioned() {
    return partitioned;
  }

  /**
   * @param partitioned
   *          the partitioned to set
   */
  public void setPartitioned(boolean partitioned) {
    this.partitioned = partitioned;
  }

  /**
   * Return the double.
   * 
   * @return the pointX the double.
   */
  public double getPointX() {
    return pointX;
  }

  /**
   * Set the double to pointX.
   * 
   * @param pointX
   *          the pointX to set
   */
  public void setPointX(double pointX) {
    this.pointX = pointX;
  }

  /**
   * Return the double.
   * 
   * @return the pointY the double.
   */
  public double getPointY() {
    return pointY;
  }

  /**
   * Set the double to pointY.
   * 
   * @param pointY
   *          the pointY to set
   */
  public void setPointY(double pointY) {
    this.pointY = pointY;
  }

  /**
   * Return the double.
   * 
   * @return the pointZ the double.
   */
  public double getPointZ() {
    return pointZ;
  }

  /**
   * Set the double to pointZ.
   * 
   * @param pointZ
   *          the pointZ to set
   */
  public void setPointZ(double pointZ) {
    this.pointZ = pointZ;
  }

  /**
   * Set the List<List<String>> to subElementsConnectAboveCrack.
   * 
   * @param subElementsConnectAboveCrack
   *          the subElementsConnectAboveCrack to set
   */
  public void setSubElementsConnectAboveCrack(List<List<String>> subElementsConnectAboveCrack) {
    this.subElementsConnectAboveCrack = subElementsConnectAboveCrack;
  }

  /**
   * Set the List<List<String>> to subElementsConnectBelowCrack.
   * 
   * @param subElementsConnectBelowCrack
   *          the subElementsConnectBelowCrack to set
   */
  public void setSubElementsConnectBelowCrack(List<List<String>> subElementsConnectBelowCrack) {
    this.subElementsConnectBelowCrack = subElementsConnectBelowCrack;
  }

  /**
   * Set the List<List<double[]>> to subElementsCoordsAboveCrack.
   * 
   * @param subElementsCoordsAboveCrack
   *          the subElementsCoordsAboveCrack to set
   */
  public void setSubElementsCoordsAboveCrack(List<List<double[]>> subElementsCoordsAboveCrack) {
    this.subElementsCoordsAboveCrack = subElementsCoordsAboveCrack;
  }

  /**
   * Set the List<List<double[]>> to subElementsCoordsBelowCrack.
   * 
   * @param subElementsCoordsBelowCrack
   *          the subElementsCoordsBelowCrack to set
   */
  public void setSubElementsCoordsBelowCrack(List<List<double[]>> subElementsCoordsBelowCrack) {
    this.subElementsCoordsBelowCrack = subElementsCoordsBelowCrack;
  }

} // end of class Partitioning2D()
