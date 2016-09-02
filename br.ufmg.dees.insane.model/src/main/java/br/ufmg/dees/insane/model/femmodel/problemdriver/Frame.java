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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Beam;
import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysismodel.Grid;
import br.ufmg.dees.insane.analysismodel.PlaneFrame;
import br.ufmg.dees.insane.analysismodel.PlaneTruss;
import br.ufmg.dees.insane.analysismodel.SpaceFrame;
import br.ufmg.dees.insane.analysismodel.SpaceTruss;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.CCSUnidimensional;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * Class representing FrameProblemDriver.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva
 * @since September 2006, last modified August 2007
 */
public class Frame extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "Frame";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getC(Element e) throws Exception {

    FrameElement e1 = (FrameElement) e;

    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = e1.getAnalysisModel().getTransformationMatrix(null, cn);
    IMatrix k = this.localCorrectedStiffnessMatrix(e1);
    IMatrix r = ((FrameElmAnalysis) e1.getAnalysisModel()).nodalRotationMatrix(ang1, ang2);
    IMatrix aux1 = new IMatrix(r.getNumCol(), t.getNumCol());
    aux1.mulTransposeRight(r, t);
    IMatrix aux2 = new IMatrix(aux1.getNumCol(), k.getNumRow());
    aux2.mul(aux1, k);
    aux1.mul(aux2, t);
    aux2.mulTransposeRight(aux1, r);

    return (aux2);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getLocalC(Element e) {
    return this.localCorrectedStiffnessMatrix((FrameElement) e);

  }

  /** {@inheritDoc} */
  @Override
  public IVector getF(Element e) throws Exception {
    IMatrix k = this.getC(e);
    IVector d = ((FrameElement) e).getCartesianNodalDisplacementsVector();
    IVector feq = this.getE(e);
    IVector p = new IVector(((FrameElement) e).getNumberOfDegreesOfFreedom());
    p.mul(k, d);
    p.sub(feq);
    return p;
  }

  /** {@inheritDoc} */
  public IVector getLocalF(Element e) throws Exception {
    IVector p = this.getF(e);
    return this.toOriginalLocal((FrameElement) e, p);
  }

  /**
   * Rotates given vector to given element's original local axis.
   * 
   * @param e element defining local axis
   * @param v the vector to be rotated
   * @return rotated vector
   */
  public IVector toOriginalLocal(FrameElement e, IVector v) {
    FrameElement e1 = e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, cn);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(v.getSize());
    r.transpose();
    aux.mul(r, v);
    IVector aux1 = new IVector(v.getSize());
    aux1.mul(t, aux);
    return (aux1);
  }

  /** {@inheritDoc} */
  @Override
  public IVector getE(Element e) {

    FrameElement e1 = (FrameElement) e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, cn);
    IVector f = this.localCorrectedEquivalentForceVector(e1);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(f.getSize());
    t.transpose();
    aux.mul(t, f);
    IVector aux1 = new IVector(f.getSize());
    aux1.mul(r, aux);
    return (aux1);

  }

  /**
   * Returns the corrected local stiffness matrix of the specified FrameElement,
   * accordingly to this AnalysisModel type. This matrix is corrected to
   * consider the liberations at the extremities of the FrameElement.
   * 
   * @param elm The FrameElement whose corrected local stiffness matrix is
   *          desired.
   * @return The corrected local stiffness matrix of the specified FrameElement,
   *         accordingly to this AnalysisModel type.
   */
  private IMatrix localCorrectedStiffnessMatrix(FrameElement elm) {
    FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();
    double[] prop = elm.getPropertiesArray();
    IMatrix mat = anl.getLocalStiffnessMatrix(prop);

    if (elm.hasLiberations()) {

      int ndf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize() * 2;

      IMatrix mat2 = new IMatrix(ndf, ndf);

      // Changing stiffness matrix because of liberations at extremity
      int l = -1;
      double kmj, klj, kll, kml;
      boolean[] liberations = elm.getLiberations();
      for (int i = 0; i < ndf; i++) {
        l++;
        if (liberations[i]) {
          kll = mat.getElement(l, l);
          for (int j = 0; j < ndf; j++) {
            for (int m = 0; m < ndf; m++) {
              kmj = mat.getElement(m, j);
              klj = mat.getElement(l, j);
              kml = mat.getElement(m, l);
              mat2.setElement(m, j, kmj - (klj / kll) * kml);
            }
          }
          mat.set(mat2);
        }
      }
    }
    return (mat);

  }

  /**
   * Returns the local equivalent nodal force vector of the specified
   * FrameElement, accordingly to this AnalysisModel type. This vector does not
   * consider the possible liberations at the extremities of the FrameElement.
   * 
   * @param elm The FrameElement whose local equivalent nodal force vector is
   *          desired.
   * @return The local equivalent nodal force vector of the specified
   *         FrameElement, accordingly to this AnalysisModel type.
   */
  @SuppressWarnings("unchecked")
  private IVector localEquivalentForceVector(FrameElement elm) {
    int ndf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize() * 2;
    int ndfByNode = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize();
    FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();
    CCSUnidimensional shp = (CCSUnidimensional) elm.getShape();

    IMatrix cn = elm.getCartesianNodalCoordsMatrix();

    IVector lEqForce = new IVector(ndf);
    IVector a = new IVector(ndfByNode);
    IVector b = new IVector(ndfByNode);
    IVector v1;
    IVector v2;
    IMatrix v3;
    IVector f1 = new IVector(ndf);
    IVector f2 = new IVector(ndf);
    IMatrix n;
    IMatrix n1;
    IMatrix n2;
    IMatrix n0;

    // Calculating equivalent forces for elmPointForces
    if (elm.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      PointLoad elmPF;
      ListIterator<PointLoad> elmPFs = ((ArrayList<PointLoad>) elm.getElementValues()
          .get(Element.POINT_DUAL_VARIABLE)).listIterator();
      while (elmPFs.hasNext()) {
        elmPF = elmPFs.next();

        // Setting the values for vector a: (fe = N * a)
        for (int i = 0; i < ndfByNode; i++) {
          a.setElement(i, elmPF.getLoad(i));
        }

        IPoint3d pt = new IPoint3d();
        pt.setX(elmPF.getCoord().getX());

        v1 = shp.getShapeFunction(pt, cn);
        v3 = shp.getDerivedShapeFunction(pt, cn);
        n = anl.getStateVariablesOperator(v3, v1, null);
        n.transpose();
        f1.mul(n, a);
        lEqForce.add(f1);
      }
    }

    // Calculating equivalent forces for elementForces
    if (elm.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      a.zero();
      ElementLoad bf;
      PointLoad pf1;
      PointLoad pf2;
      @SuppressWarnings("rawtypes")
      ListIterator<ElementLoad> bfs = ((ArrayList) elm.getElementValues()
          .get(Element.LINE_DUAL_VARIABLE)).listIterator();
      while (bfs.hasNext()) {
        bf = bfs.next();
        pf1 = bf.getPointLoadsList().get(0);
        pf2 = bf.getPointLoadsList().get(1);

        // Setting the values of the vectors a and b (lEFV =
        // IntegratedShapeFunctionMultX * a + IntegratedShapeFunction * b)
        for (int i = 0; i < ndfByNode; i++) {
          a.setElement(i,
              (pf2.getLoad(i) - pf1.getLoad(i)) / (pf2.getCoord().getX() - pf1.getCoord().getX()));
          b.setElement(i, -(a.getElement(i)) * pf2.getCoord().getX() + pf2.getLoad(i));
        }

        // Setting the arrays which contain the coordinates of the integration
        // limits
        IPoint3d a1 = new IPoint3d();
        a1.setX(pf1.getCoord().getX());
        a1.setY(pf1.getCoord().getY());
        a1.setZ(pf1.getCoord().getZ());
        IPoint3d a2 = new IPoint3d();
        a2.setX(pf2.getCoord().getX());
        a2.setY(pf2.getCoord().getY());
        a2.setZ(pf2.getCoord().getZ());

        v1 = shp.getIntegratedShapeFunctionTimesX(a1, a2, cn);
        v2 = shp.getIntegratedShapeFunction(a1, a2, cn);
        n0 = new IMatrix(v1.getSize(), 1);

        n1 = anl.getStateVariablesOperator(n0, v1, null);
        n2 = anl.getStateVariablesOperator(n0, v2, null);
        n1.transpose();
        n2.transpose();
        f1.mul(n1, a);
        f2.mul(n2, b);
        f1.add(f2);
        lEqForce.add(f1);
      }
    }

    // Calculating equivalent forces for temperature changes
    if (elm.elementValuesContainsKey(Element.TEMPERATURE_VARIATION)) {
      if (elm.getHeight() != 0) {
        f1.zero();
        f1 = new IVector(ndf);
        double factor1 = elm.getElasticity() * elm.getThermalCoefficient() * elm.getArea()
            * ((DoublePointValues) elm.getElementValues(Element.TEMPERATURE_VARIATION))
                .getDoublePointValue(1);
        double factor2 = elm.getElasticity() * elm.getThermalCoefficient() * elm.getIz()
            / elm.getHeight()
            * (((DoublePointValues) elm.getElementValues(Element.TEMPERATURE_VARIATION))
                .getDoublePointValue(2)
                - ((DoublePointValues) elm.getElementValues(Element.TEMPERATURE_VARIATION))
                    .getDoublePointValue(0));
        if (anl instanceof SpaceFrame) {
          f1.setElement(0, -factor1);
          f1.setElement(5, -factor2);
          f1.setElement(6, factor1);
          f1.setElement(11, factor2);
        } else if (anl instanceof SpaceTruss) {
          f1.setElement(0, -factor1);
          f1.setElement(3, factor2);
        } else if (anl instanceof Grid) {
          f1.setElement(2, -factor2);
          f1.setElement(5, factor2);
        } else if (anl instanceof Beam) {
          f1.setElement(1, -factor2);
          f1.setElement(3, factor2);
        } else if (anl instanceof PlaneFrame) {
          f1.setElement(0, -factor1);
          f1.setElement(2, -factor2);
          f1.setElement(3, factor1);
          f1.setElement(5, factor2);
        } else if (anl instanceof PlaneTruss) {
          f1.setElement(0, -factor1);
          f1.setElement(3, factor1);
        }
        lEqForce.add(f1);
      }
    }

    // Calculating equivalent forces for prescribed displacements on elements
    if (elm.hasElmPreDisplacements()) {
      f1.zero();
      n1 = localCorrectedStiffnessMatrix(elm);
      v1 = elm.getElmPreDisplacements();
      f2.zero();
      for (int i = 0; i < ndf; i++) {
        f2.setElement(i, v1.getElement(i));
      }
      f1.mul(n1, f2);
      lEqForce.sub(f1);
    }

    // Adding initial nodal force
    if (elm.hasInitialEquivalentNodalForces()) {
      f1 = new IVector(ndf);
      double[] iniEqforces = elm.getInitialEquivalentNodalForces();
      for (int i = 0; i < ndf; i++) {
        f1.setElement(i, iniEqforces[i]);
      }

      lEqForce.add(f1);
    }

    return (lEqForce);

  }

  /**
   * Returns the corrected local equivalent nodal force vector of the specified
   * FrameElement, accordingly to this AnalysisModel type. This matrix is
   * corrected to consider the liberations at the extremities of the
   * FrameElement.
   * 
   * @param elm The FrameElement whose corrected local equivalent nodal force
   *          vector is desired.
   * @return The corrected local equivalent nodal force vector of the specified
   *         FrameElement, accordingly to this AnalysisModel type.
   */
  protected IVector localCorrectedEquivalentForceVector(FrameElement elm) {
    IVector vec = this.localEquivalentForceVector(elm);

    if (elm.hasLiberations()) {
      int ndf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize() * 2;
      FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();

      IVector vec2 = new IVector(ndf);

      // FrameElement properties
      double[] prop = elm.getPropertiesArray();

      IMatrix mat = new IMatrix(ndf, ndf);
      mat = anl.getLocalStiffnessMatrix(prop);

      IMatrix mat2 = new IMatrix(ndf, ndf);

      int l = -1;
      double kmj, klj, kll, kml, fl, fm;
      boolean[] liberations = elm.getLiberations();
      for (int i = 0; i < ndf; i++) {
        l++;
        if (liberations[i]) {
          kll = mat.getElement(l, l);
          fl = vec.getElement(l);

          for (int j = 0; j < ndf; j++) {
            for (int m = 0; m < ndf; m++) {
              kmj = mat.getElement(m, j);
              klj = mat.getElement(l, j);
              kml = mat.getElement(m, l);
              fm = vec.getElement(m);
              vec2.setElement(m, kml / kll * fl - fm);
              mat2.setElement(m, j, kmj - (klj / kll) * kml);
            }
          }
          vec2.negate();
          vec.set(vec2);
          mat.set(mat2);
        }
      }
    }
    return (vec);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getA(Element e) {

    FrameElement e1 = (FrameElement) e;

    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    IMatrix t = e1.getAnalysisModel().getTransformationMatrix(null, cn);
    IMatrix m = ((FrameElmAnalysis) e1.getAnalysisModel())
        .getLocalMassMatrix(e1.getPropertiesArray());

    IMatrix aux1 = new IMatrix(t.getNumCol(), m.getNumRow());
    IMatrix aux2 = new IMatrix(aux1.getNumCol(), t.getNumCol());

    aux1.mulTransposeLeft(t, m);
    aux2.mul(aux1, t);

    return (aux2);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getB(Element e) {

    FrameElement e1 = (FrameElement) e;

    IMatrix cn = e.getCartesianNodalCoordsMatrix();

    IMatrix t = e1.getAnalysisModel().getTransformationMatrix(null, cn);
    IMatrix c = ((FrameElmAnalysis) e1.getAnalysisModel())
        .getLocalDampingMatrix(e1.getPropertiesArray());

    IMatrix aux1 = new IMatrix(t.getNumCol(), c.getNumRow());
    IMatrix aux2 = new IMatrix(aux1.getNumCol(), t.getNumCol());

    aux1.mulTransposeLeft(t, c);
    aux2.mul(aux1, t);

    return (aux2);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    return this.getC(e);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getTotalC(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof FrameElmAnalysis) {
      return true;
    }
    return false;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpn(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRNmComplementary(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCnm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getIncrementalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getTotalRNmComplementary(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

}
