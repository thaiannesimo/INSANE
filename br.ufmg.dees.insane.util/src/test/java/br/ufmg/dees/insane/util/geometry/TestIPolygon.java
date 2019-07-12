
package br.ufmg.dees.insane.util.geometry;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;

import org.junit.Before;
import org.junit.Test;

/**
 * The class {@link TestIPolygon} represents a unit test case for the 
 * class {@link IPolygon}.
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class TestIPolygon {

  private IPolygon polygon;
  private IPoint3d p1;
  private IPoint3d p2;
  private IPoint3d p3;
  private IPoint3d p4;
  
  /** Setup.
   * @throws Exception e
   */
  @Before
  public void setUp() throws Exception {
    p1 = new IPoint3d(1.2485698563324600E-01, 1.4859668752654700E-02);
    p2 = new IPoint3d(2.3568987447521700E+00, 4.4859896325678500E-02);
    p3 = new IPoint3d(2.1568985687456500E+00, 2.0152658478569900E+00);
    p4 = new IPoint3d(4.7885698963212200E-02, 2.0699854587856600E+00);
    ArrayList<IPoint3d> points = new ArrayList<>();
    points.add(p1);
    points.add(p2);
    points.add(p3);
    points.add(p4);
    polygon = new IPolygon(points);
  }

  @Test
  public void testGetCentroid() {
    IPoint3d centroid = polygon.getCentroid();
    assertEquals(1.0, centroid.getX(), 1.1646410764032600E+00);
    assertEquals(0.5, centroid.getY(), 1.0263248697092900E+00);
  }

  @Test
  public void testGetArea() {
    assertEquals(2.0, polygon.getArea(), 4.3670516591856500E+00);
  }
  
  @Test
  public void testGetSignedArea() {
    assertEquals(2.0, polygon.getSignedArea(), 4.3670516591856500E+00);
  }

}
