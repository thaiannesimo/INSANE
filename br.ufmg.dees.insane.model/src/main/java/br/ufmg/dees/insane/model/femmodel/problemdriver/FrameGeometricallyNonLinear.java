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

import br.ufmg.dees.insane.analysismodel.FrameElmAnalysis;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.FrameElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * Problem driver for geometrically non-linear analysis of frame elements.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since November 2007, last modified June 2008
 */
public class FrameGeometricallyNonLinear extends Frame {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "FrameGeometricallyNonLinear";
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    FrameElement e1 = (FrameElement) e;

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix ucn = e.getUpdatedCartesianNodalCoordsMatrix();
    IMatrix t = e1.getAnalysisModel().getTransformationMatrix(null, ucn);

    IMatrix k = this.localCorrectedGeoNonLinearStiffnessMatrix(e1);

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
  public IVector getE(Element e) {

    FrameElement e1 = (FrameElement) e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix ucn = e.getUpdatedCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, ucn);
    IVector f = this.localCorrectedEquivalentForceVector(e1);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(f.getSize());
    t.transpose();
    aux.mul(t, f);
    IVector aux1 = new IVector(f.getSize());
    aux1.mul(r, aux);
    return (aux1);

  }

  /** {@inheritDoc} */
  @Override
  public IVector getF(Element e) throws Exception {
    FrameElement e1 = (FrameElement) e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix ucn = e.getUpdatedCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, ucn);
    IVector f = this.localCorrectedInternalForceVector(e1);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(f.getSize());

    // Storing actions at extremities
    e1.setActionsAtExtremities(f);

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
  private IMatrix localCorrectedGeoNonLinearStiffnessMatrix(FrameElement elm) {
    FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();

    IVector u = this.toLocal(elm, elm.getCartesianNodalDisplacementsVector());

    IMatrix mat = anl.getLocalGeoNonLinearStiffnessMatrix(elm.getPropertiesArray(), u,
        elm.getActionsAtExtremitiesPreviousIteration());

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
   * Returns the corrected local internal nodal force vector of the specified
   * FrameElement, accordingly to this AnalysisModel type. This matrix is
   * corrected to consider the liberations at the extremities of the
   * FrameElement.
   * 
   * @param elm The FrameElement whose corrected local internal nodal force
   *          vector is desired.
   * @return The corrected local internal nodal force vector of the specified
   *         FrameElement, accordingly to this AnalysisModel type.
   */
  protected IVector localCorrectedInternalForceVector(FrameElement elm) {
    FrameElmAnalysis anl = (FrameElmAnalysis) elm.getAnalysisModel();
    double[] prop = elm.getPropertiesArray();

    IVector prevF = elm.getActionsAtExtremitiesPreviousIteration();
    IVector f = elm.getActionsAtExtremities();
    IVector prevU = this.toLocal(elm, elm.getCartesianNodalDisplacementsVectorPreviousIteration());
    IVector u = this.toLocal(elm, elm.getCartesianNodalDisplacementsVector());

    IVector vec = anl.getLocalInternalForceVector(prop, prevU, u, prevF, f);

    if (elm.hasLiberations()) {
      int ndf = elm.getAnalysisModel().getDOFLabels(1).get(0).getSize() * 2;

      IVector vec2 = new IVector(ndf);

      IMatrix mat = new IMatrix(ndf, ndf);
      mat = anl.getLocalGeoNonLinearStiffnessMatrix(prop, u, prevF);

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

  /**
   * Rotates given vector to given element's updated local axis.
   * 
   * @param e element defining local axis
   * @param v the vector to be rotated
   * @return rotated vector
   */
  public IVector toLocal(FrameElement e, IVector v) {
    FrameElement e1 = e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix ucn = e.getUpdatedCartesianNodalCoordsMatrix();

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, ucn);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(v.getSize());
    r.transpose();
    aux.mul(r, v);
    IVector aux1 = new IVector(v.getSize());
    aux1.mul(t, aux);
    return (aux1);
  }

  /**
   * Rotates given vector to given element's previous updated local axis.
   * 
   * @param e element defining local axis
   * @param v the vector to be rotated
   * @return rotated vector
   */
  public IVector toPreviousLocal(FrameElement e, IVector v) {
    FrameElement e1 = e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix ucn = e.getCartesianNodalCoordsMatrix();

    IVector pd = e.getCartesianNodalDisplacementsVectorPreviousIteration();

    ucn.setElement(0, 0, ucn.getElement(0, 0) + pd.getElement(0));
    ucn.setElement(0, 1, ucn.getElement(0, 1) + pd.getElement(1));
    ucn.setElement(0, 2, ucn.getElement(0, 2) + pd.getElement(2));
    ucn.setElement(1, 0, ucn.getElement(1, 0) + pd.getElement(3));
    ucn.setElement(1, 1, ucn.getElement(1, 1) + pd.getElement(4));
    ucn.setElement(1, 2, ucn.getElement(1, 2) + pd.getElement(5));

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    IMatrix t = anl.getTransformationMatrix(null, ucn);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(v.getSize());
    r.transpose();
    aux.mul(r, v);
    IVector aux1 = new IVector(v.getSize());
    aux1.mul(t, aux);
    return (aux1);
  }

  /**
   * Rotates given vector in element's actual axis to given element's previous
   * updated local axis.
   * 
   * @param e element defining local axis
   * @param v the vector to be rotated
   * @return rotated vector
   */
  public IVector fromActualToPreviousLocal(FrameElement e, IVector v) {
    FrameElement e1 = e;
    FrameElmAnalysis anl = (FrameElmAnalysis) e1.getAnalysisModel();

    IMatrix ucn = e.getCartesianNodalCoordsMatrix();
    IMatrix ucnPrev = e.getCartesianNodalCoordsMatrix();

    IVector pd = e.getCartesianNodalDisplacementsVectorPreviousIteration();

    ucnPrev.setElement(0, 0, ucn.getElement(0, 0) + pd.getElement(0));
    ucnPrev.setElement(0, 1, ucn.getElement(0, 1) + pd.getElement(1));
    ucnPrev.setElement(0, 2, ucn.getElement(0, 2) + pd.getElement(2));
    ucnPrev.setElement(1, 0, ucn.getElement(1, 0) + pd.getElement(3));
    ucnPrev.setElement(1, 1, ucn.getElement(1, 1) + pd.getElement(4));
    ucnPrev.setElement(1, 2, ucn.getElement(1, 2) + pd.getElement(5));

    // Nodal angles
    double ang1 = ((Node) e1.getIncidence().get(0)).getAngle();
    double ang2 = ((Node) e1.getIncidence().get(1)).getAngle();

    // rotating to global axis
    IMatrix t = anl.getTransformationMatrix(null, ucn);
    IMatrix r = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux = new IVector(v.getSize());
    aux.mul(r, v);
    IVector aux1 = new IVector(v.getSize());
    t.transpose();
    aux1.mul(t, aux);

    // rotating to previous axis
    IMatrix t2 = anl.getTransformationMatrix(null, ucnPrev);
    IMatrix r2 = anl.nodalRotationMatrix(ang1, ang2);
    IVector aux2 = new IVector(v.getSize());
    r2.transpose();
    aux.mul(r2, aux1);
    IVector aux3 = new IVector(v.getSize());
    aux2.mul(t2, aux3);

    return (aux3);
  }

}
