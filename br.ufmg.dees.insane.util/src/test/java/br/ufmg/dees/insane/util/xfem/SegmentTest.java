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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import junit.framework.TestCase;

/**
 * Test.
 *
 */
public class SegmentTest extends TestCase {

<<<<<<< HEAD
  private Segment s1, s2;
=======
  private Segment s1;
  private Segment s2;
>>>>>>> refs/heads/style
  private Line l1;
  private IPoint3d intersectionPoint1;
  private IPoint3d intersectionPoint2;

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   * @throws Exception
   *           exception
   */
  protected void setUp() throws Exception {
    IPoint3d p1 = new IPoint3d(1.0, 1.0);
    IPoint3d p2 = new IPoint3d(3.0, 3.0);
    IPoint3d p3 = new IPoint3d(1.0, 3.0);
    IPoint3d p4 = new IPoint3d(3.0, 1.0);
    s1 = new Segment(p1, p2);
    s2 = new Segment(p3, p4);

    IPoint3d v = new IPoint3d(1.0, 0.0);
    IPoint3d o = new IPoint3d(0.0, 2.5);
    l1 = new Line(o, v);
  }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#tearDown()
   * @throws Exception
   *           exception
   */
  protected void tearDown() throws Exception {
    /*
     * System.out.println("Intersection Point is: ");
     * System.out.print(this.intersectionPoint1.getX()); System.out.print("  ");
     * System.out.print(this.intersectionPoint1.getY()); System.out.print("  ");
     * System.out.print(this.intersectionPoint1.getZ());
     */
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.intersects(Line)'.
   */
  public void testIntersectsLine() {
    assertTrue("IntersectsLine TEST failed!!!", this.s1.intersects(this.l1));
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.util.xfem.Segment.intersects(Segment)'.
   */
  public void testIntersectsSegment() {
    assertTrue("IntersectsSegment TEST A failed!!!", this.s1.intersects(this.s2));

    IPoint3d pA = new IPoint3d(1.0, 1.0);
    IPoint3d pB = new IPoint3d(3.0, 1.0);
    Segment sAB = new Segment(pA, pB);
    IPoint3d pC = new IPoint3d(2.0, 1.0);
    IPoint3d pD = new IPoint3d(2.0, 3.0);
    Segment sCD = new Segment(pC, pD);
    assertFalse("IntersectsSegment TEST B failed!!!", sAB.intersects(sCD));
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.on(IPoint3d)'.
   */
  public void testOn() {
    IPoint3d pA = new IPoint3d(2.0, 2.0);
    assertTrue("on TEST A failed!!!", this.s1.on(pA));

    IPoint3d pB = new IPoint3d(1.9999999999, 2.0);
    assertTrue("on TEST B failed!!!", this.s1.on(pB));

    IPoint3d pC = new IPoint3d(2.0, 2.0);
    assertTrue("on TEST C failed!!!", this.s2.on(pC));

    IPoint3d p1 = new IPoint3d(2.0, 4.0);
    IPoint3d p2 = new IPoint3d(1.0, 2.0);
    Segment sX = new Segment(p1, p2);
    IPoint3d pD = new IPoint3d(1.5, 3.0);
    assertTrue("on TEST D failed!!!", sX.on(pD));

    IPoint3d p3 = new IPoint3d(3.0, 1.0);
    IPoint3d p4 = new IPoint3d(4.0, 0.0);
    Segment sY = new Segment(p3, p4);
    IPoint3d pE = new IPoint3d(2.0, 2.0);
    assertFalse("on TEST E failed!!!", sY.on(pE));
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.intersection(Line)'.
   */
  public void testIntersectionLine() {
    this.intersectionPoint2 = this.s1.intersection(this.l1);
    assertEquals("IntersectionLine TEST failed!!!", this.intersectionPoint2.getX(), 2.5);
    assertEquals("IntersectionLine TEST failed!!!", this.intersectionPoint2.getY(), 2.5);
  }

  /**
   * Test method for
   * 'br.ufmg.dees.insane.util.xfem.Segment.intersection(Segment)'.
   */
  public void testIntersectionSegment() {
    this.intersectionPoint1 = this.s1.intersection(this.s2);
    assertEquals("IntersectionSegment TEST failed!!!", this.intersectionPoint1.getX(), 2.0);
    assertEquals("IntersectionSegment TEST failed!!!", this.intersectionPoint1.getY(), 2.0);
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.isAligned(IPoint3d,
   * IPoint3d, IPoint3d)'.
   */
  public void testIsAligned() {
    IPoint3d p = new IPoint3d(2.0, 2.0);

    IPoint3d p1 = this.s1.getFirstPoint();
    IPoint3d p2 = this.s1.getSecondPoint();
    assertTrue("isAligned TEST failed!!!", this.s1.isAligned(p, p1, p2));

    IPoint3d p3 = this.s2.getFirstPoint();
    IPoint3d p4 = this.s2.getSecondPoint();
    assertTrue("isAligned TEST failed!!!", this.s2.isAligned(p, p3, p4));
  }

  /**
   * Test.
   */
  public void testIsCoincidental() {
    IPoint3d p1 = new IPoint3d(2.0, 2.0);
    IPoint3d p2 = new IPoint3d(3.0, 3.0);
    Segment sA = new Segment(p1, p2);
    Segment sB = new Segment(p2, p1);
    assertTrue("isCoincidental TEST 1 failed!!!", sA.isCoincidental(sB));

    IPoint3d p3 = new IPoint3d(3.0, 2.0);
    IPoint3d p4 = new IPoint3d(3.0, 3.0);
    Segment sC = new Segment(p3, p4);
    assertFalse("isCoincidental TEST 2 failed!!!", sC.isCoincidental(sB));

    IPoint3d p5 = new IPoint3d(2.0, 2.0);
    IPoint3d p6 = new IPoint3d(5.0, 5.0);
    Segment sD = new Segment(p5, p6);
    assertFalse("isCoincidental TEST 3 failed!!!", sD.isCoincidental(sA));

    IPoint3d p7 = new IPoint3d(3.0, 3.0);
    IPoint3d p8 = new IPoint3d(2.0, 2.0);
    Segment sE = new Segment(p7, p8);
    assertTrue("isCoincidental TEST 4 failed!!!", sE.isCoincidental(sA));
  }

}
