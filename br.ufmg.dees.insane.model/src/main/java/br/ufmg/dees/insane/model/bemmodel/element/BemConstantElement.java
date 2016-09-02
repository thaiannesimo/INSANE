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

package br.ufmg.dees.insane.model.bemmodel.element;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BL2;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.model.femmodel.shape.BT1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.femmodel.shape.SubElementable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/** */
public class BemConstantElement extends BemElement {

  private static final long serialVersionUID = 1L;

  private ElementNode elmNode;

  /**
   * The incidences which determines the geometric corners of the constant
   * element.
   */
  private ArrayList<ElementNode> geometricIncidences = new ArrayList<ElementNode>();

  /** The Shape of this Element geometry. */
  private Shape geometricShape;

  /**
   * Set the geometric incidences (interpolation points).
   * 
   * @param incidences The ArrayList of geometric incidences.
   */
  public void setGeometricIncidences(ArrayList<ElementNode> incidences) {
    for (int i = 0; i < incidences.size(); i++) {
      geometricIncidences.add(i, incidences.get(i));
    }
  }

  /**
   * Get the geometric incidences (interpolation points).
   * 
   * @return geometricIncidences The ArrayList of geometric incidences.
   */
  public ArrayList<ElementNode> getGeometricIncidences() {
    return geometricIncidences;
  }

  /**
   * Set the geometric interpolation functions.
   * 
   * @param shape A shape.
   */
  public void setGeometricShape(Shape shape) {
    geometricShape = shape;
  }

  @Override
  public Shape getGeometricShape() {
    return geometricShape;
  }

  @Override
  public void init() {

    if (this.getIncidence().size() != 1) {

      // (* Store geometric coords and create new node *)

      BemNode n = new BemNode();

      n.setLabel("N" + this.getLabel());

      double[] nodeCoords = new double[this.getAnalysisModel().getDominion()];
      double[][] geometricNodeCoords = new double[this.getIncidence().size()][this
          .getAnalysisModel().getDominion()];

      for (int i = 0; i < this.getIncidence().size(); i++) {
        for (int k = 0; k < nodeCoords.length; k++) {
          geometricNodeCoords[i][k] = this.getIncidence().get(i).getNode().getCoords()[k];
          nodeCoords[k] = nodeCoords[k] + geometricNodeCoords[i][k];
        }
      }

      for (int k = 0; k < nodeCoords.length; k++) {
        nodeCoords[k] = nodeCoords[k] / this.getIncidence().size();
      }

      n.setPoint(new IPoint3d(nodeCoords));

      // (* TEMPORARY CODE:

      if (!(getShape() instanceof BL1)) {
        n.setInternal(true);
      } else {
        BooleanPointValues bpv0 = (BooleanPointValues) this.getIncidence().get(0).getNode()
            .getNodeValues(Node.RESTRAINTS);
        BooleanPointValues bpv1 = (BooleanPointValues) this.getIncidence().get(1).getNode()
            .getNodeValues(Node.RESTRAINTS);
        BooleanPointValues bpvN = new BooleanPointValues();
        if (bpv0.getPointValue(0) && bpv1.getBooleanPointValue(0)) {
          bpvN.addPointValue(true);
        } else {
          bpvN.addPointValue(false);
        }
        if (bpv0.getPointValue(1) && bpv1.getBooleanPointValue(1)) {
          bpvN.addPointValue(true);
        } else {
          bpvN.addPointValue(false);
        }
        n.setNodeValues(Node.RESTRAINTS, bpv1);
      }

      // *)

      // (* NEXT LINES IMPOSED FOR PROGRESSIVE CELL ACTIVATION ONLY:

      for (int i = 0; i < this.getIncidence().size(); i++) {
        if (!((BemNode) this.getIncidence().get(i).getNode()).isActive() || !this.isActive()) {
          n.setActive(false);
        }
      }

      // *)

      // (* NEXT LINES IMPOSED FOR PRE-EXISTING DEGENERATION:

      int count = 0;
      int inc = 0;

      for (int i = 0; i < this.getIncidence().size(); i++) {
        if (((BemNode) this.getIncidence().get(i).getNode()).getDgn() != null) {
          count++;
          inc = i;
        }
      }
      if (count != 0) {
        n.setDgn(((BemNode) this.getIncidence().get(inc).getNode()).getDgn());
        for (int i = 0; i < this.getIncidence().size(); i++) {
          if (!((BemNode) this.getIncidence().get(i).getNode()).isInternal()) {
            ((BemNode) this.getIncidence().get(i).getNode()).setDgn(null);
          }
        }
      }

      // *)

      defineGeometricShape();
      setGeometricIncidences(this.getIncidence());
      this.getIncidence().clear();

      elmNode = new ElementNode();
      elmNode.setNode(n);
      this.getIncidence().add(elmNode);

    }

    // --------------------------------
    //

    super.init();

  }

  /** {@inheritDoc} */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {
    this.init();
  }

  /** A method to define the geometric Shape Function. */
  private void defineGeometricShape() {

    if (getShape() instanceof BL1) {
      setGeometricShape(new BL2());
    }

    if (getShape() instanceof BT1) {
      setGeometricShape(new BT3());
    }

    if (getShape() instanceof BQ1) {
      setGeometricShape(new BQ4());
    }

  }

  @Override
  public IMatrix getCartesianNodalCoordsMatrix() {

    IMatrix cN = new IMatrix(geometricIncidences.size(), this.getAnalysisModel().getDominion());
    ListIterator<ElementNode> nds = geometricIncidences.listIterator();
    int position = 0;
    while (nds.hasNext()) {
      Node node = nds.next();
      for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
        cN.setElement((position), i, node.getCoords()[i]);
      }
      position++;
    }
    return (cN);

  }

  @Override
  public boolean coincidesWithAnElementBoundaryPoint(BemNode n) {

    for (int i = 0; i < geometricIncidences.size(); i++) {
      if (n.coincides((BemNode) geometricIncidences.get(i).getNode())) {
        return true;
      }
    }
    return false;

  }

  @Override
  public int coincidesWithWhichBoundaryPoint(BemNode n) {

    for (int i = 0; i < geometricIncidences.size(); i++) {
      if (n.coincides((BemNode) geometricIncidences.get(i).getNode())) {
        return i;
      }
    }
    throw new UnsupportedOperationException();

  }

  /**
   * Check if singular.
   * 
   * @param n A BemNode.
   * @return A boolean.
   */
  public boolean checkIfSingular(BemNode n) {

    if (this.coincidesWithAnElementIncidence(n)) {
      return true;
    }
    if (this.coincidesWithAnElementBoundaryPoint(n)) {
      return true;
    }

    return false;

  }

  @Override
  public double getElementMeanLengthOfSides() {

    double meanLength = 0.0;

    if (geometricIncidences.size() > 0) {
      meanLength = geometricIncidences.get(geometricIncidences.size() - 1).getNode().getPoint()
          .distance(geometricIncidences.get(0).getNode().getPoint());
    }

    for (int i = 1; i < geometricIncidences.size(); i++) {
      meanLength = meanLength + geometricIncidences.get(i).getNode().getPoint()
          .distance(geometricIncidences.get(i - 1).getNode().getPoint());
    }

    if (geometricIncidences.size() > 0) {
      meanLength = meanLength / geometricIncidences.size();
    }

    return meanLength;

  }

  @Override
  public double getMinDistanceToAnIncidenceOrBoundaryPoint(IPoint3d p) {

    double dR = p.distance(this.getIncidence().get(0).getPoint());
    for (int i = 1; i < this.getIncidence().size(); i++) {
      if (dR > p.distance(this.getIncidence().get(i).getPoint())) {
        dR = p.distance(this.getIncidence().get(i).getPoint());
      }
    }

    for (int i = 0; i < geometricIncidences.size(); i++) {
      if (dR > p.distance(geometricIncidences.get(i).getPoint())) {
        dR = p.distance(geometricIncidences.get(i).getPoint());
      }
    }

    return dR;

  }

  @Override
  public IVector getCartesianPointCoords(double[] point, double[] lb) {
    IMatrix matrixN = getAnalysisModel().getGeometricOperator(
        geometricShape.getShapeFunction(point, getCartesianNodalCoordsMatrix(), lb));
    IVector pointCoords = new IVector(matrixN.getNumRow());
    pointCoords.mul(matrixN, getCartesianNodalCoordsVector());
    return pointCoords;
  }

  @Override
  public IVector getCartesianNodalCoordsVector() {

    IVector elmNodeCoords = new IVector(3 * geometricIncidences.size());
    ListIterator<ElementNode> nodes = geometricIncidences.listIterator();
    int j = 0;
    while (nodes.hasNext()) {
      ElementNode node = nodes.next();
      for (int i = 0; i < 3; i++) {
        elmNodeCoords.setElement(i + j, node.getCoords()[i]);
      }
      j = j + 3;
    }
    return (elmNodeCoords);
  }

  @Override
  public ArrayList<BemElement> instanciateSubElements(BemNode cp) {

    assert (getShape() instanceof SubElementable);

    ArrayList<BemElement> eSubElements = new ArrayList<BemElement>();

    if (this.coincidesWithAnElementIncidence(cp)) {

      ArrayList<double[][]> elmsNaturalCoords = ((SubElementable) getShape())
          .getSubElementsNodesNaturalCoordinatesForConstElem();
      ListIterator<double[][]> elIterator = elmsNaturalCoords.listIterator();
      while (elIterator.hasNext()) {

        double[][] elmNaturalCoords = elIterator.next();
        BemElement be = new BemElement();
        be.setShape(((SubElementable) geometricShape).getSubElementShape());

        for (int i = 0; i < elmNaturalCoords.length; i++) {
          be.addNode(new BemNode(new IPoint3d(elmNaturalCoords[i]), "-"));
        }

        be.setAnalysisModel(getAnalysisModel());

        eSubElements.add(be);

      }

    }

    if (this.coincidesWithAnElementBoundaryPoint(cp)) {

      int iSingularNode = this.coincidesWithWhichBoundaryPoint(cp);

      ArrayList<double[][]> elmsNaturalCoords = ((SubElementable) geometricShape)
          .getSubElementsNodesNaturalCoordinates(iSingularNode + 1, this.getShiftLambda());
      ListIterator<double[][]> elIterator = elmsNaturalCoords.listIterator();
      while (elIterator.hasNext()) {

        double[][] elmNaturalCoords = elIterator.next();
        BemElement be = new BemElement();
        be.setShape(((SubElementable) geometricShape).getSubElementShape());

        for (int i = 0; i < elmNaturalCoords.length; i++) {
          be.addNode(new BemNode(new IPoint3d(elmNaturalCoords[i]), "-"));
        }

        be.setAnalysisModel(getAnalysisModel());

        eSubElements.add(be);

      }

    }

    return eSubElements;

  }

  @Override
  public ArrayList<BemElement> instanciateOuterElementBoundaries(BemNode cp) {

    assert (getShape() instanceof SubElementable);

    ArrayList<BemElement> eBoundaries = new ArrayList<BemElement>();

    if (this.coincidesWithAnElementIncidence(cp)) {

      ArrayList<double[][]> elmsNaturalCoords = ((SubElementable) getShape())
          .getOuterBoundaryNodesNaturalCoordinatesForConstElem();
      ListIterator<double[][]> elIterator = elmsNaturalCoords.listIterator();
      while (elIterator.hasNext()) {

        double[][] elmNaturalCoords = elIterator.next();
        BemElement be = new BemElement();
        be.setShape(((SubElementable) getShape()).getBoundaryShape());

        for (int i = 0; i < elmNaturalCoords.length; i++) {
          be.addNode(new BemNode(new IPoint3d(
              getCartesianPointCoords(elmNaturalCoords[i], this.getShiftLambda()).toDoubleArray()),
              "-"));
        }

        be.setAnalysisModel(getAnalysisModel());

        eBoundaries.add(be);

      }

    }

    return eBoundaries;

  }

  @Override
  public IVector getElementLength() {

    if (getShape() instanceof BQ1) {

      double distance1 = 0.0;
      double distance2 = 0.0;

      IVector vLength = new IVector(2);

      distance1 = geometricIncidences.get(0).getNode().getPoint()
          .distance(geometricIncidences.get(1).getNode().getPoint());
      distance2 = geometricIncidences.get(3).getNode().getPoint()
          .distance(geometricIncidences.get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(0, distance1);
      } else {
        vLength.setElement(0, distance2);
      }

      distance1 = geometricIncidences.get(0).getNode().getPoint()
          .distance(geometricIncidences.get(3).getNode().getPoint());
      distance2 = geometricIncidences.get(1).getNode().getPoint()
          .distance(geometricIncidences.get(2).getNode().getPoint());

      if (distance1 > distance2) {
        vLength.setElement(1, distance1);
      } else {
        vLength.setElement(1, distance2);
      }

      return vLength;

    } else {

      return new IVector(1);

    }

  }

  @Override
  public double getMinDistance(Node node) {

    double dR1 = node.getPoint().distance(this.getIncidence().get(0).getPoint());
    IVector dL = getElementLength();

    return (dR1 / dL.norm());

  }

  @Override
  public IVector getExtrapolatedInternalVariable(double[] pointNaturalCoords) {

    IVector var = ((IVector) ((BemNode) this.getIncidence().get(0).getNode()).getDgn()
        .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));

    return var;

  }

  @Override
  public IVector getExtrapolatedDualInternalVariable(double[] pointNaturalCoords) {

    IVector var = ((IVector) ((BemNode) this.getIncidence().get(0).getNode()).getDgn()
        .getRepresentation().getConstitutiveVariables(Degeneration.DIVAR));

    return var;

  }

  /**
   * Return the IMatrix containing the Internal Variables in element vertices.
   * This method places all Internal Variables at each point in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in element vertices.
   */
  public IMatrix getVerticesPointInternalVariables() {

    int iNoIV = getAnalysisModel().getNumberOfInternalVariables();
    IMatrix nodalInternalVar = new IMatrix(iNoIV, geometricIncidences.size());
    for (int i = 0; i < geometricIncidences.size(); i++) {
      BemNode node = (BemNode) geometricIncidences.get(i).getNode();
      IVector nodalInternalVariables = new IVector(iNoIV);
      if (node.getDgn().getRepresentation().getConstitutiveVariables()
          .containsKey(Degeneration.IVAR)) {
        nodalInternalVariables = (IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(Degeneration.IVAR);
      }
      if (nodalInternalVariables != null) {
        for (int j = 0; j < iNoIV; j++) {
          nodalInternalVar.setElement(j, i, nodalInternalVariables.getElement(j));
        }
      }
    }
    return nodalInternalVar;

  }

  /**
   * Return the IMatrix containing the Internal Variables in element vertices.
   * This method places all Internal Variables at each point in one column of
   * output matrix.
   * 
   * @return nodalInternalVar The Internal Variables in element vertices.
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getVerticesPointDualInternalVariables() throws Exception {

    int iNoDIV = getAnalysisModel().getNumberOfDualInternalVariables();
    IMatrix nodalDualInternalVar = new IMatrix(iNoDIV, geometricIncidences.size());
    for (int i = 0; i < geometricIncidences.size(); i++) {
      BemNode node = (BemNode) geometricIncidences.get(i).getNode();
      IVector nodalDualInternalVariables = new IVector(iNoDIV);
      if (node.getDgn().getRepresentation().getConstitutiveVariables()
          .containsKey(Degeneration.DIVAR)) {
        nodalDualInternalVariables = (IVector) node.getDgn().getRepresentation()
            .getConstitutiveVariables(Degeneration.DIVAR);
      }
      if (nodalDualInternalVariables != null) {
        for (int j = 0; j < iNoDIV; j++) {
          nodalDualInternalVar.setElement(j, i, nodalDualInternalVariables.getElement(j));
        }
      }
    }
    return nodalDualInternalVar;

  }

  /**
   * Return the IMatrix containing the Extrapolated Internal Variables in
   * element vertices. This method places all Extrapolated Internal Variables at
   * each point in one column of output matrix.
   * 
   * @param key The key of the internal values of the element (ex: strains ->
   *          Key = IVAR, stresses -> Key = DIVAR).
   * @param nRow number of values
   * @param nCols number of vertices
   * @param isNormalized indicates if the extrapolated values are normalized
   * @param supValue superior value of normalization
   * @param infValue inferior value of normalization
   * @return nodalInternalVar The Extrapolated Internal Variables in all element
   *         vertices.
   */
  public IMatrix getExtrapolatedVerticesValues(String key, int nRow, int nCols,
      boolean isNormalized, double supValue, double infValue) {

    int numRows = ((IVector) ((BemNode) getIncidence().get(0).getNode()).getDgn()
        .getRepresentation().getConstitutiveVariables().get(key)).getSize();
    IMatrix values = new IMatrix(numRows, geometricIncidences.size());
    for (int i = 0; i < geometricIncidences.size(); i++) {
      BemNode node = (BemNode) geometricIncidences.get(i).getNode();
      Degeneration dg = node.getDgn();
      IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
      for (int j = 0; j < iv.getSize(); j++) {
        values.setElement(j, i, iv.getElement(j));
      }
    }
    return values;

  }

  /**
   * Returns a map with the limit points of a constant Boundary Element or Cell.
   * 
   * @return limitPoints A HashMap<String, IPoint3d> with the limit points of
   *         the constant element.
   */
  public HashMap<String, IPoint3d> getLimitPoints() {

    HashMap<String, IPoint3d> limitPoints = new HashMap<String, IPoint3d>();

    for (int i = 0; i < geometricIncidences.size(); i++) {
      IPoint3d p = new IPoint3d();
      p.setX(geometricIncidences.get(i).getNode().getX());
      p.setY(geometricIncidences.get(i).getNode().getY());
      p.setZ(geometricIncidences.get(i).getNode().getZ());
      String point = "p" + i;
      limitPoints.put(point, p);
    }

    return limitPoints;

  }

  @Override
  public IPoint3d[] getElementsBoundaryPointsList() {

    IPoint3d[] bPoints = new IPoint3d[getGeometricIncidences().size()];

    for (int i = 0; i < getGeometricIncidences().size(); i++) {

      double[] coords = new double[getAnalysisModel().getDominion()];
      coords[0] = geometricIncidences.get(i).getX();
      coords[1] = geometricIncidences.get(i).getY();
      if (coords.length > 2) {
        coords[2] = geometricIncidences.get(i).getZ();
      }

      bPoints[i] = new IPoint3d(coords);
    }

    return bPoints;
  }

}
