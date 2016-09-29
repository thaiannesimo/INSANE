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
public class ProtectedSegmentTest extends TestCase {

<<<<<<< HEAD
  private Segment s1, s2;
=======
  private Segment s1;
  private Segment s2;
>>>>>>> refs/heads/style

  // private Line l1;
  // private IPoint3d intersectionPoint1;
  // private IPoint3d intersectionPoint2;

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   * @throws Exception
   *           exception
   */
  protected void setUp() throws Exception {
    IPoint3d p1 = new IPoint3d(0.0, 250.0); // node 74 ou 137
    IPoint3d p2 = new IPoint3d(250.0, 250.0); // node 82 ou 145
    IPoint3d p3 = new IPoint3d(250.0, 250.0); // node 82
    IPoint3d p4 = new IPoint3d(250.0, 0.0); // node 125 ou 217
    s1 = new Segment(p1, p2); // horizontal inner boundary
    s2 = new Segment(p3, p4); // vertical inner boundary

    // IPoint3d v = new IPoint3d(1.0, 0.0);
    // IPoint3d o = new IPoint3d(0.0, 2.5);
    // l1 = new Line(o, v);
  }

  // /**
  // * Test method for
  // 'br.ufmg.dees.insane.util.xfem.Segment.intersects(Line)'.
  // */
  // public void testIntersectsLine() {
  // assertTrue("IntersectsLine TEST failed!!!", this.s1.intersects(this.l1));
  // }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   */
  public void testPredicates() {
    System.out.println("\ntestPredicates");

    // Segment s1b = new Segment(s1.getFirstPoint(), s1.getSecondPoint());
    IPoint3d p138 = new IPoint3d(31.25, 250.00); // node 138
    IPoint3d p143 = new IPoint3d(187.50, 250.00); // node 143
    IPoint3d p144 = new IPoint3d(218.75, 250.00); // node 144
    // IPoint3d p154 = new IPoint3d(250.00, 218.75); // node 154
    IPoint3d p163 = new IPoint3d(250.00, 187.50); // node 163
    // IPoint3d p155 = new IPoint3d(281.25, 218.75); // node 155

    Segment sa = new Segment(p143, p163);
    System.out.println("s1 proper intersects s(143, 163)? " + s1.properIntersection(sa));
    System.out.println("s2 proper intersects s(143, 163)? " + s2.properIntersection(sa));
    System.out.println("s1 intersect s(143, 163)? " + s1.intersect(sa));
    System.out.println("s2 intersect s(143, 163)? " + s2.intersect(sa));
    System.out.println("s1 intersects s(143, 163)? " + s1.intersect(sa));
    System.out.println("s2 intersects s(143, 163)? " + s2.intersect(sa));
    System.out.println();

    // Segment subS1 = new Segment(p138, p144);
    System.out.println("p138 between s1? " + s1.between(p138));
    System.out.println("p144 between s1? " + s1.between(p144));
    System.out.println();
  }

  /**
   * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.intersect(Segment)'.
   */
  public void testIntersectSegment() {
    // assertTrue("IntersectSegment TEST A failed!!!",
    // this.s1.intersect(this.s2));
    System.out.println("\ntestIntersectSegment");

    IPoint3d pA = new IPoint3d(281.25, 218.75); // node 92
    IPoint3d pB = new IPoint3d(125.00, 281.25); // node 61
    Segment sAB = new Segment(pA, pB);
    // assertTrue("s1 intersect test failed", this.s1.intersect(sAB));
    // assertTrue("s2 intersect test failed", this.s2.intersect(sAB));
    System.out.println("s1 intersect sAB? " + s1.intersect(sAB));
    System.out.println("s1 intersects sAB? " + s1.intersects(sAB));

    System.out.println("s2 intersect sAB? " + s2.intersect(sAB));
    System.out.println("s2 intersects sAB? " + s2.intersects(sAB));

    System.out.println("sAB intersect s1? " + sAB.intersect(s1));
    System.out.println("sAB intersects s1? " + sAB.intersects(s1));

    System.out.println("sAB intersect s2? " + sAB.intersect(s2));
    System.out.println("sAB intersects s2? " + sAB.intersects(s2));
    // assertTrue("s1 intersect test failed", this.s1.intersect(sAB));
    // assertTrue("s2 intersect test failed", this.s2.intersect(sAB));

    // Reversed direction
    sAB = new Segment(pB, pA);
    System.out.println("\n Reversed direction");
    System.out.println("s1 intersect sBA? " + s1.intersect(sAB));
    System.out.println("s1 intersects sBA? " + s1.intersects(sAB));

    System.out.println("s2 intersect sBA? " + s2.intersect(sAB));
    System.out.println("s2 intersects sBA? " + s2.intersects(sAB));

    System.out.println("sBA intersect s1? " + sAB.intersect(s1));
    System.out.println("sBA intersects s1? " + sAB.intersects(s1));

    System.out.println("sBA intersect s2? " + sAB.intersect(s2));
    System.out.println("sBA intersects s2? " + sAB.intersects(s2) + "\n");

    // Test on s1
    IPoint3d pC = new IPoint3d(31.25, 250.0); // node 75
    IPoint3d pD = new IPoint3d(187.50, 250.0); // node 80
    Segment sCDonS1 = new Segment(pC, pD);
    System.out.println("s1 intersect sCD? " + s1.intersect(sCDonS1));
    System.out.println("s1 intersects sCD? " + s1.intersects(sCDonS1));

    System.out.println("s2 intersect sCD? " + s2.intersect(sCDonS1));
    System.out.println("s2 intersects sCD? " + s2.intersects(sCDonS1));

    System.out.println("sCD intersect s1? " + sCDonS1.intersect(s1));
    System.out.println("sCD intersects s1? " + sCDonS1.intersects(s1));

    System.out.println("sCD intersect s2? " + sCDonS1.intersect(s2));
    System.out.println("sCD intersects s2? " + sCDonS1.intersects(s2));

    // // Test is on segment
    // System.out.println("s1 is on sCD? " + s1.isOn(sCDonS1));
    // System.out.println("s2 is on sCD? " + s2.isOn(sCDonS1));
    // System.out.println("sCD is on s1? " + sCDonS1.isOn(s1));
    // System.out.println("sCD is on s2? " + sCDonS1.isOn(s2));

    // Reversed direction
    sCDonS1 = new Segment(pD, pC);
    System.out.println("\n Reversed direction");
    System.out.println("s1 intersect sCD? " + s1.intersect(sCDonS1));
    System.out.println("s1 intersects sCD? " + s1.intersects(sCDonS1));

    System.out.println("s2 intersect sCD? " + s2.intersect(sCDonS1));
    System.out.println("s2 intersects sCD? " + s2.intersects(sCDonS1));

    System.out.println("sCD intersect s1? " + sCDonS1.intersect(s1));
    System.out.println("sCD intersects s1? " + sCDonS1.intersects(s1));

    System.out.println("sCD intersect s2? " + sCDonS1.intersect(s2));
    System.out.println("sCD intersects s2? " + sCDonS1.intersects(s2) + "\n");

    // // Test is on segment
    // System.out.println("s1 is on sCD? " + s1.isOn(sCDonS1));
    // System.out.println("s2 is on sCD? " + s2.isOn(sCDonS1));
    // System.out.println("sCD is on s1? " + sCDonS1.isOn(s1));
    // System.out.println("sCD is on s2? " + sCDonS1.isOn(s2) + "\n");

    // Test s1 intercepts s1, s1 is on s1
    sCDonS1 = new Segment(s1.getFirstPoint(), s1.getSecondPoint());
    System.out.println("s1 intersect s1? " + s1.intersect(sCDonS1));
    System.out.println("s1 intersects s1? " + s1.intersects(sCDonS1));

    System.out.println("s1 intersect s2? " + s1.intersect(s2));
    System.out.println("s1 intersects s2? " + s1.intersects(s2));

    System.out.println("s2 intersect s1? " + s2.intersect(s1));
    System.out.println("s2 intersects s1? " + s2.intersects(s1) + "\n");
    // System.out.println("s1 is on s1? " + s1.isOn(sCDonS1) + "\n");

    // Test on s2
    IPoint3d pE = new IPoint3d(250.0, 125.00); // node 115
    IPoint3d pF = new IPoint3d(250.0, 62.50); // node 120
    Segment sEFonS2 = new Segment(pE, pF);
    System.out.println("s1 intersect sEF? " + s1.intersect(sEFonS2));
    System.out.println("s1 intersects sEF? " + s1.intersects(sEFonS2));

    System.out.println("s2 intersect sEF? " + s2.intersect(sEFonS2));
    System.out.println("s2 intersects sEF? " + s2.intersects(sEFonS2));

    System.out.println("sEF intersect s1? " + sEFonS2.intersect(s1));
    System.out.println("sEF intersects s1? " + sEFonS2.intersects(s1));

    System.out.println("sEF intersect s2? " + sEFonS2.intersect(s2));
    System.out.println("sEF intersects s2? " + sEFonS2.intersects(s2));

    // // Test is on segment
    // System.out.println("s1 is on sEF? " + s1.isOn(sEFonS2));
    // System.out.println("s2 is on sEF? " + s2.isOn(sEFonS2));
    // System.out.println("sEF is on s1? " + sEFonS2.isOn(s1));
    // System.out.println("sEF is on s2? " + sEFonS2.isOn(s2));

    // Reversed direction
    sEFonS2 = new Segment(pF, pE);
    System.out.println("\n Reversed direction");
    System.out.println("s1 intersect sEF? " + s1.intersect(sEFonS2));
    System.out.println("s1 intersects sEF? " + s1.intersects(sEFonS2));

    System.out.println("s2 intersect sEF? " + s2.intersect(sEFonS2));
    System.out.println("s2 intersects sEF? " + s2.intersects(sEFonS2));

    System.out.println("sEF intersect s1? " + sEFonS2.intersect(s1));
    System.out.println("sEF intersects s1? " + sEFonS2.intersects(s1));

    System.out.println("sEF intersect s2? " + sEFonS2.intersect(s2));
    System.out.println("sEF intersects s2? " + sEFonS2.intersects(s2) + "\n");

    // // Test is on segment
    // System.out.println("s1 is on sEF? " + s1.isOn(sEFonS2));
    // System.out.println("s2 is on sEF? " + s2.isOn(sEFonS2));
    // System.out.println("sEF is on s1? " + sEFonS2.isOn(s1));
    // System.out.println("sEF is on s2? " + sEFonS2.isOn(s2));
  }

  // /**
  // * Test method for
  // 'br.ufmg.dees.insane.util.xfem.Segment.intersects(Segment)'.
  // */
  // public void testIntersectsSegment() {
  // // assertTrue("IntersectsSegment TEST A failed!!!",
  // this.s1.intersects(this.s2));
  // System.out.println("\ntestIntersectsSegment");
  //
  // IPoint3d pA = new IPoint3d(281.25, 218.75); // node 92
  // IPoint3d pB = new IPoint3d(125.00, 281.25); // node 61
  // Segment sAB = new Segment(pA, pB);
  // // assertTrue("s1 intersect test failed", this.s1.intersects(sAB));
  // // assertTrue("s2 intersect test failed", this.s2.intersects(sAB));
  // System.out.println("s1 intersects sAB? " + s1.intersects(sAB));
  // System.out.println("s2 intersects sAB? " + s2.intersects(sAB));
  // System.out.println("sAB intersects s1? " + sAB.intersects(s1));
  // System.out.println("sAB intersects s2? " + sAB.intersects(s2));
  //
  // // assertTrue("s1 intersect test failed", this.s1.intersects(sAB));
  // // assertTrue("s2 intersect test failed", this.s2.intersects(sAB));
  //
  // // Reversed direction
  // sAB = new Segment(pB, pA);
  // System.out.println("\n Reversed direction");
  // System.out.println("s1 intersects sBA? " + s1.intersects(sAB));
  // System.out.println("s2 intersects sBA? " + s2.intersects(sAB));
  // System.out.println("sBA intersects s1? " + sAB.intersects(s1));
  // System.out.println("sBA intersects s2? " + sAB.intersects(s2) + "\n");
  //
  // // Test on s1
  // IPoint3d pC = new IPoint3d( 31.25, 250.0); // node 75
  // IPoint3d pD = new IPoint3d(187.50, 250.0); // node 80
  // Segment sCDonS1 = new Segment(pC, pD);
  // System.out.println("s1 intersects sCD? " + s1.intersects(sCDonS1));
  // System.out.println("s2 intersects sCD? " + s2.intersects(sCDonS1));
  // System.out.println("sCD intersects s1? " + sCDonS1.intersects(s1));
  // System.out.println("sCD intersects s2? " + sCDonS1.intersects(s2));
  //
  // // Test is on segment
  // System.out.println("s1 is on sCD? " + s1.isOn(sCDonS1));
  // System.out.println("s2 is on sCD? " + s2.isOn(sCDonS1));
  // System.out.println("sCD is on s1? " + sCDonS1.isOn(s1));
  // System.out.println("sCD is on s2? " + sCDonS1.isOn(s2));
  //
  // // Reversed direction
  // sCDonS1 = new Segment(pD, pC);
  // System.out.println("\n Reversed direction");
  // System.out.println("s1 intersects sCD? " + s1.intersects(sCDonS1));
  // System.out.println("s2 intersects sCD? " + s2.intersects(sCDonS1));
  // System.out.println("sCD intersects s1? " + sCDonS1.intersects(s1));
  // System.out.println("sCD intersects s2? " + sCDonS1.intersects(s2));
  //
  // // Test is on segment
  // System.out.println("s1 is on sCD? " + s1.isOn(sCDonS1));
  // System.out.println("s2 is on sCD? " + s2.isOn(sCDonS1));
  // System.out.println("sCD is on s1? " + sCDonS1.isOn(s1));
  // System.out.println("sCD is on s2? " + sCDonS1.isOn(s2) + "\n");
  //
  // // Test s1 intercepts s1, s1 is on s1
  // sCDonS1 = new Segment(s1.getFirstPoint(), s1.getSecondPoint());
  // System.out.println("s1 intersects s1? " + s1.intersects(sCDonS1));
  // System.out.println("s1 intersects s2? " + s1.intersects(s2));
  // System.out.println("s2 intersects s1? " + s2.intersects(s1));
  // System.out.println("s1 is on s1? " + s1.isOn(sCDonS1) + "\n");
  //
  // // Test on s2
  // IPoint3d pE = new IPoint3d(250.0, 125.00); // node 115
  // IPoint3d pF = new IPoint3d(250.0, 62.50); // node 120
  // Segment sEFonS2 = new Segment(pE, pF);
  // System.out.println("s1 intersects sEF? " + s1.intersects(sEFonS2));
  // System.out.println("s2 intersects sEF? " + s2.intersects(sEFonS2));
  // System.out.println("sEF intersects s1? " + sEFonS2.intersects(s1));
  // System.out.println("sEF intersects s2? " + sEFonS2.intersects(s2));
  //
  // // Test is on segment
  // System.out.println("s1 is on sEF? " + s1.isOn(sEFonS2));
  // System.out.println("s2 is on sEF? " + s2.isOn(sEFonS2));
  // System.out.println("sEF is on s1? " + sEFonS2.isOn(s1));
  // System.out.println("sEF is on s2? " + sEFonS2.isOn(s2));
  //
  // // Reversed direction
  // sEFonS2 = new Segment(pF, pE);
  // System.out.println("\n Reversed direction");
  // System.out.println("s1 intersects sEF? " + s1.intersects(sEFonS2));
  // System.out.println("s2 intersects sEF? " + s2.intersects(sEFonS2));
  // System.out.println("sEF intersects s1? " + sEFonS2.intersects(s1));
  // System.out.println("sEF intersects s2? " + sEFonS2.intersects(s2) +
  // "\n");
  //
  // // Test is on segment
  // System.out.println("s1 is on sEF? " + s1.isOn(sEFonS2));
  // System.out.println("s2 is on sEF? " + s2.isOn(sEFonS2));
  // System.out.println("sEF is on s1? " + sEFonS2.isOn(s1));
  // System.out.println("sEF is on s2? " + sEFonS2.isOn(s2));
  // }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   */
  public void testIntersectsSegmentOnProtectedBoundary() {
    System.out.println("\ntestIntersectsSegmentOnProtectedBoundary");

    // Segment s1b = new Segment(s1.getFirstPoint(), s1.getSecondPoint());
    IPoint3d p138 = new IPoint3d(31.25, 250.00); // node 138
    IPoint3d p143 = new IPoint3d(187.50, 250.00); // node 143
    IPoint3d p144 = new IPoint3d(218.75, 250.00); // node 144
    IPoint3d p154 = new IPoint3d(250.00, 218.75); // node 154
    IPoint3d p163 = new IPoint3d(250.00, 187.50); // node 163
    IPoint3d p155 = new IPoint3d(281.25, 218.75); // node 155

    Segment subS1 = new Segment(p138, p144);
    System.out.println("s1 intersects subS1? " + s1.intersects(subS1));
    System.out.println("s2 intersects subS1? " + s2.intersects(subS1));
    System.out.println("subS1 intersects s1? " + subS1.intersects(s1));
    System.out.println("subS1 intersects s2? " + subS1.intersects(s2));
    System.out.println("subS1.A is on s1? " + s1.on(subS1.getFirstPoint()));
    System.out.println("subS1.B is on s1? " + s1.on(subS1.getSecondPoint()));
    System.out.println();

    Segment subS2 = new Segment(p154, p163);
    System.out.println("s1 intersects subS2? " + s1.intersects(subS2));
    System.out.println("s2 intersects subS2? " + s2.intersects(subS2));
    System.out.println("subS2 intersects s1? " + subS2.intersects(s1));
    System.out.println("subS2 intersects s2? " + subS2.intersects(s2));
    System.out.println("subS2.A is on s2? " + s2.on(subS2.getFirstPoint()));
    System.out.println("subS2.B is on s2? " + s2.on(subS2.getSecondPoint()));
    System.out.println();

    Segment sA1B2 = new Segment(s1.getFirstPoint(), s2.getSecondPoint());
    System.out.println("s1 intersects sA1B2? " + s1.intersects(sA1B2));
    System.out.println("s2 intersects sA1B2? " + s2.intersects(sA1B2));
    System.out.println();

    Segment sAB = new Segment(p143, p154);
    Segment sCD = new Segment(p143, p155);

    // assertTrue("s1 intersect test failed", this.s1.intersects(sAB));
    // assertTrue("s2 intersect test failed", this.s2.intersects(sAB));
    System.out.println("s1 intersects sAB? " + s1.intersects(sAB));
    System.out.println("s2 intersects sAB? " + s2.intersects(sCD));
    System.out.println("sAB intersects s1? " + sAB.intersects(s1));
    System.out.println("sAB intersects s2? " + sAB.intersects(s2));
    System.out.println("A is on s1?  " + s1.on(sAB.getFirstPoint()));
    System.out.println("A is on s2?  " + s2.on(sAB.getFirstPoint()));
    System.out.println("B is on s1?  " + s1.on(sAB.getSecondPoint()));
    System.out.println("B is on s2?  " + s2.on(sAB.getSecondPoint()));
    System.out.println();

    sAB = new Segment(p143, p163);
    System.out.println("s1 intersects sAB? " + s1.intersects(sAB));
    System.out.println("s2 intersects sAB? " + s2.intersects(sAB));
    System.out.println("sAB intersects s1? " + sAB.intersects(s1));
    System.out.println("sAB intersects s2? " + sAB.intersects(s2));
    System.out.println();

  }

  /**
   * (non-Javadoc).
   * 
   * @see junit.framework.TestCase#setUp()
   */
  public void testTrincaVertical() {
    System.out.println("\ntest trinca vertical");

    double eps = 1.0e-8;
    Segment tr = new Segment(new IPoint3d(450, 120), new IPoint3d(450, -eps));
    IPoint3d p01 = new IPoint3d(390, 0);
    IPoint3d p02 = new IPoint3d(390, 60);
    IPoint3d p03 = new IPoint3d(390, 120);
    IPoint3d p04 = new IPoint3d(450 - eps, 0); // = p07
    IPoint3d p05 = new IPoint3d(450 - eps, 60); // = p08
    IPoint3d p06 = new IPoint3d(450, 120); // trinca
    IPoint3d p07 = new IPoint3d(450 + eps, 0); // = p04
    IPoint3d p08 = new IPoint3d(450 + eps, 60); // = p05
    IPoint3d p09 = new IPoint3d(510, 0);
    IPoint3d p10 = new IPoint3d(510, 60);
    IPoint3d p11 = new IPoint3d(510, 120);

    Segment s210 = new Segment(p02, p10);
    Segment s511 = new Segment(p05, p11);
    Segment s14 = new Segment(p01, p04);
    Segment s15 = new Segment(p01, p05);
    Segment s25 = new Segment(p02, p05);
    Segment s17 = new Segment(p01, p07);
    Segment s18 = new Segment(p01, p08);
    Segment s19 = new Segment(p01, p09);
    Segment s28 = new Segment(p02, p08);
    Segment s38 = new Segment(p03, p08);
    Segment s47 = new Segment(p04, p07);
    Segment s57 = new Segment(p05, p07);
    Segment s58 = new Segment(p05, p08);
    Segment s59 = new Segment(p05, p09);
    Segment s64 = new Segment(p06, p04);
    Segment s65 = new Segment(p06, p05);
    Segment s67 = new Segment(p06, p07);
    Segment s68 = new Segment(p06, p08);

    // true
    System.out.println("s2_10 intersects trinca? " + s210.intersects(tr));
    System.out.println("s5_11 intersects trinca? " + s511.intersects(tr));
    System.out.println("s1_7  intersects trinca? " + s17.intersects(tr));
    System.out.println("s1_8  intersects trinca? " + s18.intersects(tr));
    System.out.println("s1_9  intersects trinca? " + s19.intersects(tr));
    System.out.println("s2_8  intersects trinca? " + s28.intersects(tr));
    System.out.println("s3_8  intersects trinca? " + s38.intersects(tr));
    System.out.println("s4_7  intersects trinca? " + s47.intersects(tr));
    System.out.println("s5_7  intersects trinca? " + s57.intersects(tr));
    System.out.println("s5_8  intersects trinca? " + s58.intersects(tr));
    System.out.println("s5_9  intersects trinca? " + s59.intersects(tr));
    // false
    System.out.println("s1_4  intersects trinca? " + s14.intersects(tr));
    System.out.println("s1_5  intersects trinca? " + s15.intersects(tr));
    System.out.println("s2_5  intersects trinca? " + s25.intersects(tr));
    System.out.println("s6_4  intersects trinca? " + s64.intersects(tr));
    System.out.println("s6_5  intersects trinca? " + s65.intersects(tr));
    System.out.println("s6_7  intersects trinca? " + s67.intersects(tr));
    System.out.println("s6_8  intersects trinca? " + s68.intersects(tr));
  }
  // /**
  // * Test method for 'br.ufmg.dees.insane.util.xfem.Segment.on(IPoint3d)'.
  // */
  // public void testOn() {
  // IPoint3d pA = new IPoint3d(2.0, 2.0);
  // assertTrue("on TEST A failed!!!", this.s1.on(pA));
  //
  // IPoint3d pB = new IPoint3d(1.9999999999, 2.0);
  // assertTrue("on TEST B failed!!!", this.s1.on(pB));
  //
  // IPoint3d pC = new IPoint3d(2.0, 2.0);
  // assertTrue("on TEST C failed!!!", this.s2.on(pC));
  //
  // IPoint3d p1 = new IPoint3d(2.0, 4.0);
  // IPoint3d p2 = new IPoint3d(1.0, 2.0);
  // Segment sX = new Segment(p1, p2);
  // IPoint3d pD = new IPoint3d(1.5, 3.0);
  // assertTrue("on TEST D failed!!!", sX.on(pD));
  //
  // IPoint3d p3 = new IPoint3d(3.0, 1.0);
  // IPoint3d p4 = new IPoint3d(4.0, 0.0);
  // Segment sY = new Segment(p3, p4);
  // IPoint3d pE = new IPoint3d(2.0, 2.0);
  // assertFalse("on TEST E failed!!!", sY.on(pE));
  // }
  //
  // /**
  // * Test method for
  // 'br.ufmg.dees.insane.util.xfem.Segment.intersection(Line)'.
  // */
  // public void testIntersectionLine() {
  // this.intersectionPoint2 = this.s1.intersection(this.l1);
  // assertEquals("IntersectionLine TEST failed!!!",
  // this.intersectionPoint2.getX(), 2.5);
  // assertEquals("IntersectionLine TEST failed!!!",
  // this.intersectionPoint2.getY(), 2.5);
  // }
  //
  // /**
  // * Test method for
  // 'br.ufmg.dees.insane.util.xfem.Segment.intersection(Segment)'.
  // */
  // public void testIntersectionSegment() {
  // this.intersectionPoint1 = this.s1.intersection(this.s2);
  // assertEquals("IntersectionSegment TEST failed!!!",
  // this.intersectionPoint1.getX(), 2.0);
  // assertEquals("IntersectionSegment TEST failed!!!",
  // this.intersectionPoint1.getY(), 2.0);
  // }
  //
  // /**
  // * Test method for
  // 'br.ufmg.dees.insane.util.xfem.Segment.isAligned(IPoint3d, IPoint3d,
  // * IPoint3d)'.
  // */
  // public void testIsAligned() {
  // IPoint3d p = new IPoint3d(2.0, 2.0);
  //
  // IPoint3d p1 = this.s1.getFirstPoint();
  // IPoint3d p2 = this.s1.getSecondPoint();
  // assertTrue("isAligned TEST failed!!!", this.s1.isAligned(p, p1, p2));
  //
  // IPoint3d p3 = this.s2.getFirstPoint();
  // IPoint3d p4 = this.s2.getSecondPoint();
  // assertTrue("isAligned TEST failed!!!", this.s2.isAligned(p, p3, p4));
  // }
  //
  // /**
  // * Test.
  // */
  // public void testIsCoincidental() {
  // IPoint3d p1 = new IPoint3d(2.0, 2.0);
  // IPoint3d p2 = new IPoint3d(3.0, 3.0);
  // Segment sA = new Segment(p1, p2);
  // Segment sB = new Segment(p2, p1);
  // assertTrue("isCoincidental TEST 1 failed!!!", sA.isCoincidental(sB));
  //
  // IPoint3d p3 = new IPoint3d(3.0, 2.0);
  // IPoint3d p4 = new IPoint3d(3.0, 3.0);
  // Segment sC = new Segment(p3, p4);
  // assertFalse("isCoincidental TEST 2 failed!!!", sC.isCoincidental(sB));
  //
  // IPoint3d p5 = new IPoint3d(2.0, 2.0);
  // IPoint3d p6 = new IPoint3d(5.0, 5.0);
  // Segment sD = new Segment(p5, p6);
  // assertFalse("isCoincidental TEST 3 failed!!!", sD.isCoincidental(sA));
  //
  // IPoint3d p7 = new IPoint3d(3.0, 3.0);
  // IPoint3d p8 = new IPoint3d(2.0, 2.0);
  // Segment sE = new Segment(p7, p8);
  // assertTrue("isCoincidental TEST 4 failed!!!", sE.isCoincidental(sA));
  // }

}
