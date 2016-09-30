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
 * Line Test.
 *
 */
public class LineTest extends TestCase {

  private Line l1;
  private Line l2;
  private Line l3;
  private Line l4;
  private Line l5;
  private Line l6;
  private Line l7;
  private Line l8;
  private Line l9;
  private Segment s1;
  private Segment s2;
  private Segment s3;
  private Segment s4;
  private Segment s5;
  private Segment s6;
  private Segment s7;
  private Segment s8;
  private Segment s9;
  private IPoint3d intersectionPoint1;
  private IPoint3d intersectionPoint2;
  private IPoint3d intersectionPoint3;
  private IPoint3d intersectionPoint4;
  private IPoint3d intersectionPoint5;
  private IPoint3d intersectionPoint6;
  private IPoint3d intersectionPoint7;
  private IPoint3d intersectionPoint8;
  private IPoint3d intersectionPoint9;

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   * @throws Exception
   *           exception
   */
  protected void setUp() throws Exception {
    super.setUp();
    IPoint3d o1 = new IPoint3d(1.0, 3.0);
    IPoint3d v1 = new IPoint3d(1.0, -1.0);
    l1 = new Line(o1, v1);
    IPoint3d fp1 = new IPoint3d(1.0, 1.0);
    IPoint3d sp1 = new IPoint3d(3.0, 3.0);
    s1 = new Segment(fp1, sp1);

    IPoint3d o2 = new IPoint3d(0.0, 2.5);
    IPoint3d v2 = new IPoint3d(1.0, -0.5);
    l2 = new Line(o2, v2);
    IPoint3d fp2 = new IPoint3d(3.0, 2.0);
    IPoint3d sp2 = new IPoint3d(4.0, 3.0);
    s2 = new Segment(fp2, sp2);

    IPoint3d o3 = new IPoint3d(0.0, 2.5);
    IPoint3d v3 = new IPoint3d(1.0, 0.5);
    l3 = new Line(o3, v3);
    IPoint3d fp3 = new IPoint3d(3.0, 3.0);
    IPoint3d sp3 = new IPoint3d(4.0, 2.0);
    s3 = new Segment(fp3, sp3);

    IPoint3d o4 = new IPoint3d(-1.0, -1.0);
    IPoint3d v4 = new IPoint3d(-1.0, -1.0);
    l4 = new Line(o4, v4);
    IPoint3d fp4 = new IPoint3d(0.0, -3.0);
    IPoint3d sp4 = new IPoint3d(-4.0, -3.0);
    s4 = new Segment(fp4, sp4);

    IPoint3d o5 = new IPoint3d(1.0, 3.0);
    IPoint3d v5 = new IPoint3d(1.0, -1.0);
    l5 = new Line(o5, v5);
    IPoint3d fp5 = new IPoint3d(2.0, 2.0);
    IPoint3d sp5 = new IPoint3d(3.0, 3.0);
    s5 = new Segment(fp5, sp5);

    IPoint3d o6 = new IPoint3d(1.0, 3.0);
    IPoint3d v6 = new IPoint3d(1.0, -1.0);
    l6 = new Line(o6, v6);
    IPoint3d fp6 = new IPoint3d(1.0, 1.0);
    IPoint3d sp6 = new IPoint3d(2.0, 2.0);
    s6 = new Segment(fp6, sp6);

    IPoint3d o7 = new IPoint3d(0.0, 0.0);
    IPoint3d v7 = new IPoint3d(1.0, 1.0);
    l7 = new Line(o7, v7);
    IPoint3d fp7 = new IPoint3d(3.0, 1.0);
    IPoint3d sp7 = new IPoint3d(4.0, 0.0);
    s7 = new Segment(fp7, sp7);
    this.intersectionPoint7 = l7.intersection(s7);

    IPoint3d o8 = new IPoint3d(0.0, 0.0);
    IPoint3d v8 = new IPoint3d(1.0, 0.000000000000000000000001);
    l8 = new Line(o8, v8);
    IPoint3d fp8 = new IPoint3d(3.0, 0.0);
    IPoint3d sp8 = new IPoint3d(3.0, 1.0);
    s8 = new Segment(fp8, sp8);
    this.intersectionPoint8 = l8.intersection(s8);

    IPoint3d o9 = new IPoint3d(2.0, 0.0);
    IPoint3d v9 = new IPoint3d(0.0, 1.0);
    l9 = new Line(o9, v9);
    IPoint3d fp9 = new IPoint3d(1.0, 1.0);
    IPoint3d sp9 = new IPoint3d(2.0, 2.0);
    s9 = new Segment(fp9, sp9);
    this.intersectionPoint9 = l9.intersection(s9);
  }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#tearDown()
   * @throws Exception
   *           exception
   */
  protected void tearDown() throws Exception {
    super.tearDown();
    System.out.println("Intersection Point is: ");
    System.out.print(this.intersectionPoint9.getX());
    System.out.print("  ");
    System.out.print(this.intersectionPoint9.getY());
    System.out.print("  ");
    System.out.print(this.intersectionPoint9.getZ());
    System.out.println();
  }

  /**
   * Test.
   */
  public void testIntersectsSegment() {
    assertTrue("IntersectsSegment TEST1 failed!!!", this.l1.intersects(this.s1));
    assertFalse("IntersectsSegment TEST2 failed!!!", this.l2.intersects(this.s2));
    assertFalse("IntersectsSegment TEST3 failed!!!", this.l3.intersects(this.s3));
    assertTrue("IntersectsSegment TEST4 failed!!!", this.l4.intersects(this.s4));
    assertTrue("IntersectsSegment TEST5 failed!!!", this.l5.intersects(this.s5));
    assertTrue("IntersectsSegment TEST6 failed!!!", this.l6.intersects(this.s6));
  }

  /**
   * Test.
   */
  public void testIntersectionSegment() {
    intersectionPoint1 = this.l1.intersection(this.s1);
    assertEquals("IntersectionSegment TEST1(X) failed!!!", this.intersectionPoint1.getX(), 2.0);
    assertEquals("IntersectionSegment TEST1(Y) failed!!!", this.intersectionPoint1.getY(), 2.0);

    intersectionPoint2 = this.l2.intersection(this.s2);
    assertEquals("IntersectionSegment TEST2(X) failed!!!", this.intersectionPoint2.getX(), 2.3333333333333335);
    assertEquals("IntersectionSegment TEST2(Y) failed!!!", this.intersectionPoint2.getY(), 1.3333333333333335);

    intersectionPoint3 = this.l3.intersection(this.s3);
    assertEquals("IntersectionSegment TEST3(X) failed!!!", this.intersectionPoint3.getX(), 2.3333333333333335);
    assertEquals("IntersectionSegment TEST3(Y) failed!!!", this.intersectionPoint3.getY(), 3.6666666666666665);

    intersectionPoint4 = this.l4.intersection(this.s4);
    assertEquals("IntersectionSegment TEST4(X) failed!!!", this.intersectionPoint4.getX(), -2.9999999999999996);
    assertEquals("IntersectionSegment TEST4(Y) failed!!!", this.intersectionPoint4.getY(), -3.0);

    intersectionPoint5 = this.l5.intersection(this.s5);
    assertEquals("IntersectionSegment TEST5(X) failed!!!", this.intersectionPoint5.getX(), 2.0);
    assertEquals("IntersectionSegment TEST5(Y) failed!!!", this.intersectionPoint5.getY(), 2.0);

    intersectionPoint6 = this.l6.intersection(this.s6);
    assertEquals("IntersectionSegment TEST6(X) failed!!!", this.intersectionPoint6.getX(), 2.0);
    assertEquals("IntersectionSegment TEST6(Y) failed!!!", this.intersectionPoint6.getY(), 2.0);

    intersectionPoint7 = intersectionPoint8;
    intersectionPoint8 = intersectionPoint7;
  }

}
