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
import br.ufmg.dees.insane.analysismodel.GeometricallyNonLinearAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.CoRotationalFrameElement;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeInitialStrainEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeTemperatureVariationEquivalentNodalValue;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * Problem driver for geometrically non-linear analysis of frame elements.
 * 
 * @author Jonatas Medeiros, Joao Felipe Melo and Roque Pitangueira
 * @since May 2010, last modified May 2017
 */
public abstract class GeometricallynonlinearplaneframemodelCorotational extends Frame {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "GeometricallynonlinearplaneframemodelCorotational";
  }


  @Override
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
    //add Point Equivalent Node Values
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues()
          .get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e
          .getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Line Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_INITIAL_INTERNAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementLineInitialStrainLoad> initialVariables = 
          (ArrayList<ElementLineInitialStrainLoad>) e
          .getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineInitialStrainEquivalentNodalValue equivalenteNodalValues 
            = new LineInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_TEMPERATURE_VARIATION)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementLineTemperatureVariationLoad> dualVariables 
          = (ArrayList<ElementLineTemperatureVariationLoad>) e
            .getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineTemperatureVariationEquivalentNodalValue equivalenteNodalValues = 
            new LineTemperatureVariationEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Area Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e
          .getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Area Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_INITIAL_INTERNAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementAreaInitialStrainLoad> initialVariables 
          = (ArrayList<ElementAreaInitialStrainLoad>) e
          .getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaInitialStrainEquivalentNodalValue equivalenteNodalValues 
            = new AreaInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Area Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_TEMPERATURE_VARIATION)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementAreaTemperatureVariationLoad> dualVariables = 
          (ArrayList<ElementAreaTemperatureVariationLoad>) e
              .getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaTemperatureVariationEquivalentNodalValue equivalenteNodalValues 
            = new AreaTemperatureVariationEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Volume Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e
          .getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Volume Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementVolumeInitialStrainLoad> initialVariables = 
          (ArrayList<ElementVolumeInitialStrainLoad>) e
              .getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeInitialStrainEquivalentNodalValue equivalenteNodalValues 
            = new VolumeInitialStrainEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }
    // add Volume Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_TEMPERATURE_VARIATION)) {
      @SuppressWarnings("unchecked")
      ArrayList<ElementVolumeTemperatureVariationLoad> dualVariables  = 
          (ArrayList<ElementVolumeTemperatureVariationLoad>) e
              .getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeTemperatureVariationEquivalentNodalValue equivalenteNodalValues 
            = new VolumeTemperatureVariationEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    return e1;
  }

  @Override
  public IMatrix getC(Element e) throws Exception {

    AnalysisModel am = e.getAnalysisModel();
    IMatrix u = e.getCartesianNodalDisplacementsMatrix();
    IMatrix cn = e.getCartesianNodalCoordsMatrix();
    IVector coRotRot = ((CoRotationalFrameElement) e).getCoRotatedRotations();
    double alfa = ((CoRotationalFrameElement) e).getAlfa();
    IMatrix coRotTransf = ((GeometricallyNonLinearAnalysisModel) am)
        .getCoRotationalTransformationMatrix(u, cn, alfa);

    IMatrix finalStiffnessMatrix = new IMatrix(6, 6);

    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();

    while (gns.hasNext()) {
      Degeneration dg = gns.next();

      IMatrix matrixC = dg.mountC();

      double nc = dg.getRepresentation().getNaturalcoords().getCsi1();

      IMatrix b = ((GeometricallyNonLinearAnalysisModel) am)
          .getInternalVariablesOperator(u, cn, nc, coRotRot);

      IMatrix klocalaux = new IMatrix(3, 2);
      klocalaux.mulTransposeLeft(b, matrixC);
      IMatrix klocal = new IMatrix(3, 3);
      klocal.mul(klocalaux, b);

      IMatrix kglobalaux = new IMatrix(6, 3);
      kglobalaux.mulTransposeLeft(coRotTransf, klocal);
      IMatrix kglobal = new IMatrix(6, 6);
      kglobal.mul(kglobalaux, coRotTransf);

      double jac = ((GeometricallyNonLinearAnalysisModel) am).getJacobianTransformation(cn);
      double weight = dg.getRepresentation().getWeight();
      double coeff = e.getElmCoefficient();
      double integrationCoef = (weight * jac * coeff);

      kglobal.scale(integrationCoef);
      finalStiffnessMatrix.add(kglobal);
    }
    return finalStiffnessMatrix;
  }

  /** {@inheritDoc} 
  /* @throws Exception */
  public IMatrix getIncrementalC(Element e) throws Exception {
    IMatrix k = new IMatrix(6, 6);
    k.add(this.getConstitutiveStiffnessMatrix(e));
    k.add(this.getGeometricStiffnessMatrix(e));
    k.add(this.getHigherOrderGeometricStiffnessMatrix(e));
    return k;
  }
  
  /**
   * Returns the Constitutive Stiffness Matrix of the Co-rotational element.
   * @param e element
   * @return kElastic, which is the Constitutive Stiffness Matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getConstitutiveStiffnessMatrix(Element e) throws Exception {
    return new IMatrix(6, 6);
  }
  
  /**
   * Returns the Geometric Stiffness Matrix of the Co-rotational element.
   * @param e element
   * @return matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getGeometricStiffnessMatrix(Element e) throws Exception {
    return new IMatrix(6, 6);
  }
  
  /**
   * Returns the Higher Order Geometric Stiffness Matrix of the Co-rotational element.
   * @param e element
   * @return matrix
   * @throws Exception An Exception can be thrown
   */
  public IMatrix getHigherOrderGeometricStiffnessMatrix(Element e) throws Exception {
    return new IMatrix(6, 6);
  }
}
