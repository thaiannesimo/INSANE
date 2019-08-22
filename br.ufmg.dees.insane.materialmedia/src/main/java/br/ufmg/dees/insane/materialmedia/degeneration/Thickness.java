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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.OnePointConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.materialpoint.MaterialPoint;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.geometricproperties.PrescribedGeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

/**
 * A class representing Thickness Degeneration.
 * @author Marcos Fonseca, Samuel Penna, Roque Pitangueira
 * @since 02/12/2005
 * @version 17/05/2013
 */
public class Thickness extends Degeneration {

  private static final long serialVersionUID = 1L;

  /** The generalized strain of the CrossSection. */
  public static final String GENERALIZED_STRAINS = "GENERALIZED_STRAINS";

  @Override
  public IMatrix mountC() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      IVector strains = this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(Thickness.GENERALIZED_STRAINS));
      IVector strainsL = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle()).mul(strains);
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strainsL);
      IMatrix aux4 = mpt.getCm().mountC(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolume().getDz());
      IMatrix transform = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle());
      aux4.mul(transform);
      transform.transpose();
      transform.mul(aux4);
      aux.add(aux4);
    }
    return aux;
  }
  
  @Override
  public IMatrix mountA() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      IVector strains = this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(Thickness.GENERALIZED_STRAINS));
      IVector strainsL = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle()).mul(strains);
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strainsL);
      IMatrix aux4 = mpt.getCm().mountA(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolume().getDz());
      IMatrix transform = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle());
      aux4.mul(transform);
      transform.transpose();
      transform.mul(aux4);
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IMatrix mountCt() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IMatrix aux4 = mpt.getCm().mountCt(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(), mpt.getPreviousVariables());
      aux4.setScale(mpt.getVolume().getDz());
      IMatrix transform = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle());
      aux4.mul(transform);
      transform.transpose();
      transform.mul(aux4);
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IMatrix mountCs() throws Exception {
    IMatrix aux = new IMatrix(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables(), this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables());
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      IMatrix aux4 = mpt.getCm().mountCs(mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables());
      aux4.setScale(mpt.getVolume().getDz());
      IMatrix transform = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle());
      aux4.mul(transform);
      transform.transpose();
      transform.mul(aux4);
      aux.add(aux4);
    }
    return aux;
  }

  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    IVector generalizedStress = null;
    this.getRepresentation().getConstitutiveVariables().put(Thickness.GENERALIZED_STRAINS, v);
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mpt = mps.next();
      mpt.setConstitutiveVariables(OnePointConstModel.COORDS, mpt.getPoint());
      IVector strains = this.getMpInternalVariables(mpt.getLabel(), (IVector) this.getRepresentation().getConstitutiveVariables().get(Thickness.GENERALIZED_STRAINS));
      IVector strainsL = mpt.getContinuousPointModel().getMaterialDirectionMatrix(mpt.getAngle()).mul(strains);
      mpt.setConstitutiveVariables(OnePointConstModel.STRAINS, strainsL);
      if (mpt.getCm() instanceof UnifiedConstitutiveModel) {
        ((UnifiedConstitutiveModel) mpt.getCm()).getFilter().updateConstitutivesVariables(strainsL, mpt.getContinuousPointModel(), mpt.getMaterial(), mpt.getConstitutiveVariables(),
            mpt.getPreviousVariables());
      }
      // Tensor s = (Tensor)
      // mpt.getConstitutiveVariables().get(ElastoPlasticConstitutiveModelFilter.STRESS_TENSOR);
      // generalizedStress =
      // mpt.getContinuousPointModel().getActiveDualInternalVariablesVector(s.getTensor());
    }

    IMatrix aux = this.mountCs();
    generalizedStress = aux.mul(v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, generalizedStress);

    return generalizedStress;
  }

  /**
   * Returns the GeometricProperties of this Degeneration.
   * @return Returns the GeometricProperties of this Degeneration.
   */
  public GeometricProperties getGeometricProperties() {
    ArrayList<Double> properties = new ArrayList<Double>();
    properties.add(0, 1.0);
    properties.add(1, 1.0);
    properties.add(2, 1.0);
    properties.add(3, 1.0);
    properties.add(4, 1.0);
    PrescribedGeometricProperties gp = new PrescribedGeometricProperties();
    gp.setProperties(properties);
    return gp;
  }

  @Override
  public void update() {
    this.getRepresentation().getPreviousVariables().put(Thickness.GENERALIZED_STRAINS, this.getRepresentation().getConstitutiveVariables().get(Thickness.GENERALIZED_STRAINS));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.update();
    }
  }

  @Override
  public void init() {
    this.getRepresentation().setConstitutiveVariables(new HashMap<Object, Object>(1));
    this.getRepresentation().setPreviousVariables(new HashMap<Object, Object>(1));
    this.getRepresentation().getPreviousVariables().put(Thickness.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(Thickness.GENERALIZED_STRAINS, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    ListIterator<MaterialPoint> mps = this.getMaterialPoints().listIterator();
    while (mps.hasNext()) {
      MaterialPoint mp = mps.next();
      mp.init();
    }
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfInternalVariables()));
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, new IVector(this.getRepresentation().getAnalysisModel().getNumberOfDualInternalVariables()));
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof PlaneStress || am instanceof ReissnerMindlinPlate || am instanceof KirchhoffPlate || am instanceof PolarPlane) {
      return true;
    }
    return false;
  }

  @Override
  public HashMap<String, Double> getDegenerationValues() {
    return null;
  }

  @Override
  public void setDegenerationValues(String key, double d) {

  }

}