/**
 * 
 */
package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

/**
 * @author lapo
 *
 */
public class IntegrationCellVertex {

  private String label;

  private IPoint3d point;

  private Vertex vertex;

  private Face face;

  private Edge edge;

  /**
   * 
   */
  public IntegrationCellVertex() {
    // TODO Auto-generated constructor stub
  }
  
  /**
   * 
   * @param label
   * @param point
   */
  public IntegrationCellVertex(String label, IPoint3d point) {
    this.label = label;
    this.point = point;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public IPoint3d getPoint() {
    return point;
  }

  public void setPoint(IPoint3d point) {
    this.point = point;
  }

  public Vertex getContainingVertex() {
    return vertex;
  }

  public void setContainingVertex(Vertex vertex) {
    this.vertex = vertex;
  }

  public Face getContainingFace() {
    return face;
  }

  public void setContainingFace(Face face) {
    this.face = face;
  }

  public Edge getContainingEdge() {
    return edge;
  }

  public void setContainingEdge(Edge edge) {
    this.edge = edge;
  }

  /**
   * Sort the vertices in a counterclockwise order.
   * @param points
   * @return
   */
  public static ArrayList<IntegrationCellVertex> sortVertices(ArrayList<IntegrationCellVertex> points) {

    //Set the list of vertices and calculating the center
    IntegrationCellVertex center = new IntegrationCellVertex();
    double x = 0;
    double y = 0;
    ArrayList<IntegrationCellVertex> vertices = new ArrayList<>();
    Iterator<IntegrationCellVertex> verticesIterator = points.iterator();
    while (verticesIterator.hasNext()) {
      IntegrationCellVertex vertex = verticesIterator.next();
      vertices.add(vertex);
      x += vertex.getPoint().getX();
      y += vertex.getPoint().getY();
    }
    IPoint3d centerPoint = new IPoint3d(x / vertices.size(), y / vertices.size());
//    center.getPoint().setX(x / vertices.size());
//    center.getPoint().setY(y / vertices.size());
    center.setPoint(centerPoint);

//    Collections.shuffle(vertices, new Random(0));

    Collections.sort(vertices, byAngleComparator(center));

    return vertices;
  }

  /**
  * Sort the vertices in a counterclockwise order.
  * This method was adopted by https://leetcode.com/problems/erect-the-fence/discuss/103302/Java-Graham-scan-with-adapted-sorting-to-deal-with-collinear-points/138612/
  * @param points unsorted list of IntegrationCellVertex
  * @param r IntegrationCellVertex positioned on the node
  * @param he half-edge data structure that contain the list of IntegrationCellVertex
  * @return sorted list of IntegrationCellVertex
  */
  public static ArrayList<IntegrationCellVertex> sortVertices(ArrayList<IntegrationCellVertex> points, IntegrationCellVertex r, HalfEdgeDataStructure he) {
    ArrayList<IntegrationCellVertex> sortedPoints = new ArrayList<>();
    
    Edge edge01 = points.get(0).edge;
    
    ArrayList<Face> faces01 = he.getFaces(edge01);
    
    Face face01 = faces01.get(0);
    
    if (ccw(points.get(0), ((IntegrationCellVertex) face01.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX)), r) > 0) {
      sortedPoints.add(points.get(0));
      sortedPoints.add((IntegrationCellVertex) face01.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
    } else {
      sortedPoints.add(points.get(1));
      ArrayList<Face> faces02 = he.getFaces(points.get(1).getContainingEdge());
      Face face02 = faces02.get(0);
      sortedPoints.add((IntegrationCellVertex) face02.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
    }
    
    int i = 0;
    while (points.size() - 2 > i) {
      i = i + 2;
      for (Edge edge : he.getEdges(sortedPoints.get(i-1).face)) {
        if (! edge.isSimilarTo(sortedPoints.get(i-2).edge)) {
          for (IntegrationCellVertex icv : points) {
            if (icv.edge != null) {
              if (icv.edge.isSimilarTo(edge)) {
                sortedPoints.add(icv);
                break;
              }
            }
          }
        }
      }
      
      if (points.size() - 2 > i) {
        for (Face face : he.getFaces(sortedPoints.get(i).edge)) {
          if (! face.getId().equals(sortedPoints.get(i-1).face.getId())) {
            sortedPoints.add((IntegrationCellVertex) face.getValue(MeshfreeModel.INTEGRATION_CELL_VERTEX));
          }
        }
      }
    }
    
    sortedPoints.add(0, r);

    return sortedPoints;
  }

  /**
  * Sort the vertices in a counterclockwise order.
  * This method was adopted by https://leetcode.com/problems/erect-the-fence/discuss/103302/Java-Graham-scan-with-adapted-sorting-to-deal-with-collinear-points/138612/
  * @param points unsorted list of IntegrationCellVertex
  * @param r IntegrationCellVertex positioned on the node
  * @return sorted list of IntegrationCellVertex
  */
  public static ArrayList<IntegrationCellVertex> sortVertices(ArrayList<IntegrationCellVertex> points, IntegrationCellVertex r) {
    //    public List<Point2D.Double> outerTrees(Point2D.Double[] points) {
    if (points.size() <= 1) {
      return points;
    }
    sortByPolar(points, r);
    return points;
  }                               

  /**
   * Verify the direction of the angle between three IntegrationCellVertex.
   * @return positive if counter-clockwise, negative if clockwise, 0 if collinear
   */
  private static double ccw(IntegrationCellVertex a, IntegrationCellVertex b, IntegrationCellVertex c) {
    double ang = (a.getPoint().getX() * b.getPoint().getY() - a.getPoint().getY() * b.getPoint().getX() 
        + b.getPoint().getX() * c.getPoint().getY() - b.getPoint().getY() 
        * c.getPoint().getX() + c.getPoint().getX() * a.getPoint().getY() 
        - c.getPoint().getY() * a.getPoint().getX());
    return ang;       
  }

  /**
   * Calculate the distance between two IntegrationCellVertex.
   * @return distance square of |p - q|.
   */
  private static double dist(IntegrationCellVertex p, IntegrationCellVertex q) {
    double d = ((p.getPoint().getX() - q.getPoint().getX()) * (p.getPoint().getX() - q.getPoint().getX())
        + (p.getPoint().getY() - q.getPoint().getY()) * (p.getPoint().getY() - q.getPoint().getY()));
    return d;
  }

  /**
   * Sort a list of IntegrationCellVertex by angle and distance.
   * @param points list of IntegrationCellVertex
   * @param r reference point
   */
  private static void sortByPolar(ArrayList<IntegrationCellVertex> points, IntegrationCellVertex r) {
    points.remove(r);
    Collections.sort(points, (p, q) -> {
      double compPolar = ccw(p, r, q);
      double compDist = dist(p, r) - dist(q, r); 
      return compPolar == 0 ? valor(compDist) : valor(compPolar);
    });
    points.add(0, r);
    // find collinear points in the end positions
    IntegrationCellVertex p = points.get(0);
    IntegrationCellVertex q = points.get(points.size() - 1);
    int i = points.size() - 2;
    while (i >= 0 && ccw(p, q, points.get(i)) == 0) {
      i--;
    }
    // reverse sort order of collinear points in the end positions
    for (int l = i + 1, h = points.size() - 1; l < h; l++, h--) {
      IntegrationCellVertex tmp = points.get(l);
      points.set(l, points.get(h));
      points.set(h, tmp);
    }
  }

  /**
   * Convert a double value to int to use in the sort method.
   * @param val double value
   * @return
   */
  private static int valor(double val) {
    if (val > 0.0) {
      return 1;
    } else {
      if (val < 0.0) {
        return -1;
      } else {
        return 0;
      }
    }
  }
  
  /**
   * Creates a comparator that compares points by the angle that the line
   * between the given center and the point has to the x-axis.
   * 
   * @param center The center
   * @return The comparator
   */
  public static Comparator<IntegrationCellVertex> byAngleComparator(IntegrationCellVertex center)
  {
    final double centerX = center.getPoint().getX();
    final double centerY = center.getPoint().getY();
    return new Comparator<IntegrationCellVertex>()
    {
      @Override
      public int compare(IntegrationCellVertex p0, IntegrationCellVertex p1)
      {
        double angle0 = angleToX(
            centerX, centerY, p0.getPoint().getX(), p0.getPoint().getY());
        double angle1 = angleToX(
            centerX, centerY, p1.getPoint().getX(), p1.getPoint().getY());
        return Double.compare(angle0, angle1);
      }
    };
  }

  /**
   * Computes the angle, in radians, that the line from (x0,y0) to (x1,y1) 
   * has to the x axis
   * 
   * @param x0 The x-coordinate of the start point of the line
   * @param y0 The y-coordinate of the start point of the line
   * @param x1 The x-coordinate of the end point of the line
   * @param y1 The y-coordinate of the end point of the line
   * @return The angle, in radians, that the line has to the x-axis
   */
  private static double angleToX(
      double x0, double y0, double x1, double y1)
  {
    double dx = x1 - x0;
    double dy = y1 - y0;
    double angleRad = Math.atan2(dy, dx); 
    return angleRad;
  }
}
