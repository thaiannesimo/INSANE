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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementArea;
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementVolume;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * A class representing a shape function in natural coords.
 *
 * @author Flavio Fonseca, Marcelo Lucas, Roque Pitangueira, Samir Silva, Samuel
 *         Silva Penna
 * @since September 2003, last modified 24/08/2012
 */

public abstract class Shape {

  /**
   * Returns the IVector containing the values of shape function evaluated in
   * provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the IVector containing the values of shape function evaluated in
   * provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public IVector getGeometricShapeFunction(double[] g, IMatrix cN) {
    return getShapeFunction(g, cN);
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evaluated in provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evaluated in provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getGeometricDerivedShapeFunction(double[] g, IMatrix cN) {
    return getDerivedShapeFunction(g, cN);
  }

  /**
   * Returns the IVector containing the values of shape function evaluated in
   * provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @param lb The shift parameter.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public IVector getShapeFunction(double[] g, IMatrix cN, double[] lb) {
    return getShapeFunction(g, cN);
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evaluated in provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @param lb The shift parameter.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, double[] lb) {
    return getDerivedShapeFunction(g, cN);
  }

  /**
   * Returns the IMatrix containing the values of shape function derived twice
   * and evaluated in provided points.
   * 
   * @param g The array containing the natural coordinates in which the shape
   *          function will be evaluated.
   * @param cN The matrix containing nodal coordinates in Cartesian system.
   * @return The IMatrix containing the values of shape function derived twice
   *         in and evaluated in provided points.
   */
  public abstract IMatrix getSecondDerivedShapeFunction(double[] g, IMatrix cN);

  /**
   * Return the IMatrix containing nodal coordinates of this shape in natural
   * system.
   * 
   * @return The IMatrix with nodal coordinates of this shape in natural system.
   */
  public abstract IMatrix getNaturalNodalCoords();

  /**
   * Returns the type of this Shape function.
   * 
   * @return The type of this shape function.
   */
  public abstract String getType();

  /**
   * Returns the number of points in one direction to exact integration of this
   * shape function times itself.
   * 
   * @return The number of points to exact integration
   */
  public abstract int getIntegrationOrder();

  /**
   * Returns the integration order to exact integration of the derived of this
   * shape function times itself.
   * 
   * @return An array of 3 positions with the integration orders.
   */
  public abstract int[] getDerivedIntegrationOrder();

  /**
   * Returns the number of nodes of this shape.
   * 
   * @return The number of nodes of this shape.
   */
  public abstract int getNumberOfNodes();

  /**
   * Returns the number of natural coords of this shape.
   * 
   * @return The number of natural coords of this shape.
   */
  public int getNumberOfNaturalCoords() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the lines that describes this shape.
   * 
   * @param incidence The element nodes
   * @return The lines that describes this shape.
   */
  public abstract ArrayList<ElementLine> getLines(ArrayList<ElementNode> incidence);

  /**
   * Returns the areas that describes this shape.
   * 
   * @param incidence The element nodes
   * @return The areas that describes this shape.
   */
  public abstract ArrayList<ElementArea> getAreas(ArrayList<ElementNode> incidence);

  /**
   * Returns the volumes that describes this shape.
   * 
   * @param incidence The element nodes
   * @return The volumes that describes this shape.
   */
  public abstract ArrayList<ElementVolume> getVolumes(ArrayList<ElementNode> incidence);

  /**
   * Returns the shape that describes the volume geometry of this shape.
   * 
   * @return The volume shape of this shape.
   */
  public abstract Shape getVolumeShape();

  /**
   * Returns the shape that describes the area geometry of this shape.
   * 
   * @return The area shape of this shape.
   */
  public abstract Shape getAreaShape();

  /**
   * Returns the shape that describes the line geometry of this shape.
   * 
   * @return The line shape of this shape.
   */
  public abstract Shape getLineShape();

  /**
   * Returns the element instance associated with this shape.
   * 
   * @return The element instance associated with this shape
   */
  public abstract Element getElement();

  /**
   * @param l the length of this element
   * @return a list of node weiths to be used in a nodal integration scheme
   */
  public ArrayList<Double> getNodeIntegrationWeigths(double l) {
    return null;
  }

  /**
   * Returns the IVector containing the values of shape function evaluated in
   * provided points (calculated in global coordinates - for gfem shape
   * function).
   * 
   * @param naturalCoords The array containing the natural coordinates in which
   *          the shape function will be evaluated.
   * @param natCoordsInGlobCoords The naturalCoords mapped in global coords.
   * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates
   *          in cartesian system.
   * @param incidence The ArrayList containing elements' nodes.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public IVector getShapeFunction(double[] naturalCoords, IVector natCoordsInGlobCoords,
      IMatrix cartesianNodalCoordsMatrix, ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Returns the IVector containing the values of shape function evaluated in
   * provided points (calculated in global coordinates - for gfem shape
   * function).
   * 
   * @param naturalCoords The array containing the natural coordinates in which
   *          the shape function will be evaluated.
   * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates
   *          in cartesian system.
   * @param incidence The ArrayList containing elements' nodes.
   * @return The IVector containing the values of shape function evaluated in
   *         provided points.
   */
  public IVector getShapeFunction(double[] naturalCoords, IMatrix cartesianNodalCoordsMatrix,
      ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Sets the PU shape (for GFem model).
   * 
   * @param oldShape The PU shape to be set.
   */
  public void setOriginalShape(Shape oldShape) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the OriginalShape (PU shape from original FEM shape).
   * 
   * @return The OriginalShape (PU shape from original FEM shape).
   */
  public Shape getOriginalShape() {
    return null;
  }

  /**
   * Returns the IMatrix containing the values of shape function derived and
   * evaluated in provided points (calculated in global coordinates - for gfem
   * derived shape function).
   * 
   * @param naturalCoords The array containing the natural coordinates in which
   *          the shape function will be evaluated.
   * @param natCoordsInGlobCoords The naturalCoords mapped in global coords.
   * @param cartesianNodalCoordsMatrix The matrix containing nodal coordinates
   *          in Cartesian system.
   * @param incidence The ArrayList containing elements' nodes.
   * @return The IMatrix containing the values of shape function derived in and
   *         evaluated in provided points.
   */
  public IMatrix getDerivedShapeFunction(double[] naturalCoords, IVector natCoordsInGlobCoords,
      IMatrix cartesianNodalCoordsMatrix, ArrayList<ElementNode> incidence) {
    // TODO Auto-generated method stub
    return null;
  }

  /**
   * Checks if an given analysisModel is combinable with this Shape.
   * 
   * @param a The element model to be checked.
   * @return Returns true if the analysis model is combinable with this Shape.
   */
  public abstract boolean isCombinable(Element a);

  /**
   * Generates a list of the shapes that combine with a given analysis model.
   * 
   * @param elm The given analysis model
   * @return An array with the shapes that combine with the given analysis model
   */
  public static ArrayList<Shape> getCombinables(Element elm) {
    ArrayList<Shape> shapeList = new ArrayList<Shape>();
    ArrayList<Shape> all = Shape.getInstanciables();
    for (int i = 0; i < all.size(); i++) {
      Shape s = all.get(i);
      if (s.isCombinable(elm)) {
        shapeList.add(s);
      }
    }
    return shapeList;
  }

  /**
   * Returns a list with all instanciable shapes.
   * 
   * @return A list with all instanciable shapes.
   */
  public static ArrayList<Shape> getInstanciables() {
    ArrayList<Shape> is = new ArrayList<Shape>();
    is.add(new Bfs());
    is.add(new Ckz());
    is.add(new Cowper());
    is.add(new H20());
    is.add(new H8());
    is.add(new HermiteL2());
    is.add(new L2());
    is.add(new L3());
    is.add(new L4());
    is.add(new ContactL2());
    is.add(new ContactL3());
    is.add(new ContactL4());
    is.add(new ContactQ4());
    is.add(new ContactQ8());
    is.add(new LinearCubic1DCart());
    is.add(new Mzc());
    is.add(new Q4());
    is.add(new Q8());
    is.add(new Q8QP1());
    is.add(new Q8QP2());
    is.add(new Q8QPC());
    is.add(new Q9());
    is.add(new Q9H());
    is.add(new Q16());
    is.add(new RmCiQ4());
    is.add(new RmCiQ8());
    is.add(new RmCiQ9());
    is.add(new RmCiT6());
    is.add(new T10());
    is.add(new T3());
    is.add(new T6());
    is.add(new T6QP());
    is.add(new Tetra10());
    is.add(new Tetra4());
    is.add(new EnrichedShape());

    return is;
  }

  /**
   * Creates a instance of Shape according with its label.
   * 
   * @param s The string label of the Shape to be created
   * @return A instance of Shape according with its label
   */
  public static Shape createInstance(String s) {
    if (s.equals(AnalyticBfs.class.getSimpleName())) {
      return new AnalyticBfs();
    }
    if (s.equals(AnalyticCkz.class.getSimpleName())) {
      return new AnalyticCkz();
    }
    if (s.equals(AnalyticCowper.class.getSimpleName())) {
      return new AnalyticCowper();
    }
    if (s.equals(AnalyticMzc.class.getSimpleName())) {
      return new AnalyticMzc();
    }
    if (s.equals(Bfs.class.getSimpleName())) {
      return new Bfs();
    }
    if (s.equals(Bfs.class.getSimpleName())) {
      return new Bfs();
    }
    if (s.equals(Ckz.class.getSimpleName())) {
      return new Ckz();
    }
    if (s.equals(Cowper.class.getSimpleName())) {
      return new Cowper();
    }
    if (s.equals(H20.class.getSimpleName())) {
      return new H20();
    }
    if (s.equals(H8.class.getSimpleName())) {
      return new H8();
    }
    if (s.equals(HermiteL2.class.getSimpleName())) {
      return new HermiteL2();
    }
    if (s.equals(L2.class.getSimpleName())) {
      return new L2();
    }
    if (s.equals(L3.class.getSimpleName())) {
      return new L3();
    }
    if (s.equals(ContactL2.class.getSimpleName())) {
      return new ContactL2();
    }
    if (s.equals(ContactL3.class.getSimpleName())) {
      return new ContactL3();
    }
    if (s.equals(ContactQ4.class.getSimpleName())) {
      return new ContactQ4();
    }
    if (s.equals(L4.class.getSimpleName())) {
      return new L4();
    }
    if (s.equals(LinearCubic1DCart.class.getSimpleName())) {
      return new LinearCubic1DCart();
    }
    if (s.equals(Mzc.class.getSimpleName())) {
      return new Mzc();
    }
    if (s.equals(Q4.class.getSimpleName())) {
      return new Q4();
    }
    if (s.equals(Q4FlatTop.class.getSimpleName())) {
      return new Q4FlatTop();
    }
    if (s.equals(Q8.class.getSimpleName())) {
      return new Q8();
    }
    if (s.equals(Q12.class.getSimpleName())) {
      return new Q12();
    }
    if (s.equals(Q8QP1.class.getSimpleName())) {
      return new Q8QP1();
    }
    if (s.equals(Q8QP2.class.getSimpleName())) {
      return new Q8QP2();
    }
    if (s.equals(Q8QPC.class.getSimpleName())) {
      return new Q8QPC();
    }
    if (s.equals(Q9.class.getSimpleName())) {
      return new Q9();
    }
    if (s.equals(Q9H.class.getSimpleName())) {
      return new Q9H();
    }
    if (s.equals(Q16.class.getSimpleName())) {
      return new Q16();
    }
    if (s.equals(RmCiQ4.class.getSimpleName())) {
      return new RmCiQ4();
    }
    if (s.equals(RmCiQ8.class.getSimpleName())) {
      return new RmCiQ8();
    }
    if (s.equals(RmCiQ9.class.getSimpleName())) {
      return new RmCiQ9();
    }
    if (s.equals(RmCiT6.class.getSimpleName())) {
      return new RmCiT6();
    }
    if (s.equals(BH20.class.getSimpleName())) {
      return new BH20();
    }
    if (s.equals(BH8.class.getSimpleName())) {
      return new BH8();
    }
    if (s.equals(BL2.class.getSimpleName())) {
      return new BL2();
    }
    if (s.equals(BL3.class.getSimpleName())) {
      return new BL3();
    }
    if (s.equals(BQ4.class.getSimpleName())) {
      return new BQ4();
    }
    if (s.equals(BQ8.class.getSimpleName())) {
      return new BQ8();
    }
    if (s.equals(T10.class.getSimpleName())) {
      return new T10();
    }
    if (s.equals(T3.class.getSimpleName())) {
      return new T3();
    }
    if (s.equals(T6.class.getSimpleName())) {
      return new T6();
    }
    if (s.equals(T6QP.class.getSimpleName())) {
      return new T6QP();
    }
    if (s.equals(Tetra10.class.getSimpleName())) {
      return new Tetra10();
    }
    if (s.equals(Tetra4.class.getSimpleName())) {
      return new Tetra4();
    }

    if (s.equals(FlatShellCkz.class.getSimpleName())) {
      return new FlatShellCkz();
    }
    if (s.equals(FlatShellDkq.class.getSimpleName())) {
      return new FlatShellDkq();
    }
    if (s.equals(FlatShellDkt.class.getSimpleName())) {
      return new FlatShellDkt();
    }
    if (s.equals(FlatShellCkz.class.getSimpleName())) {
      return new FlatShellCkz();
    }
    if (s.equals(FlatShellMzc.class.getSimpleName())) {
      return new FlatShellMzc();
    }
    if (s.equals(FlatShellRmCiQ4.class.getSimpleName())) {
      return new FlatShellRmCiQ4();
    }
    if (s.equals(FlatShellRmCiQ8.class.getSimpleName())) {
      return new FlatShellRmCiQ8();
    }
    if (s.equals(FlatShellRmCiQ9.class.getSimpleName())) {
      return new FlatShellRmCiQ9();
    }
    if (s.equals(FlatShellRmCiT6.class.getSimpleName())) {
      return new FlatShellRmCiT6();
    }
    if (s.equals(FlatShellQ4.class.getSimpleName())) {
      return new FlatShellQ4();
    }
    if (s.equals(FlatShellQ8.class.getSimpleName())) {
      return new FlatShellQ8();
    }
    if (s.equals(FlatShellQ9.class.getSimpleName())) {
      return new FlatShellQ9();
    }
    if (s.equals(FlatShellT3.class.getSimpleName())) {
      return new FlatShellT3();
    }
    if (s.equals(FlatShellT6.class.getSimpleName())) {
      return new FlatShellT6();
    }
    if (s.equals(FlatShellQ4.class.getSimpleName())) {
      return new FlatShellT10();
    }
    return null;
  }

}
