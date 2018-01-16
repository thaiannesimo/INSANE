
package br.ufmg.dees.insane.util.geometry;

import static org.junit.Assert.*;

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
  
  @Before
  public void setUp() throws Exception {
    p1 = new IPoint3d(0.0, 0.0);
    p2 = new IPoint3d(2.0, 0.0);
    p3 = new IPoint3d(2.0, 1.0);
    p4 = new IPoint3d(0.0, 1.0);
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
    assertEquals(1.0, centroid.getX(), 1.0E-14);
    assertEquals(0.5, centroid.getY(), 1.0E-14);
  }

  @Test
  public void testGetArea() {
    assertEquals(2.0, polygon.getArea(), 1.0E-14);
  }

}
