/**
 *
 */
package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Random;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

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
   * Creates a comparator that compares points by the angle that the line
   * between the given center and the point has to the x-axis.
   *
   * @param center The center
   * @return The comparator
   */
  private static Comparator<IntegrationCellVertex> byAngleComparator(IntegrationCellVertex center)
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
