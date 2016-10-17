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

package br.ufmg.dees.insane.materialMedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.HashMap;

/**
 * A class representing a cross section whose properties are given by the user.
 * 
 * @author Flavio Fonseca, Roque Pitangueira, Samir Silva, Marcos Fonseca
 * @since 20/09/2006, last modified October 2007
 */
public class NonLinearPrescribedDegeneration extends PrescribedDegeneration implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs a Prescribed Degeneration. */
  public NonLinearPrescribedDegeneration() {
    super();
  }

  /** {@inheritDoc} */
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector moment = repr.getCm().mountDualInternalVariableVector(v, am, this.getMaterial(),
        repr.getConstitutiveVariables(), repr.getPreviousVariables());
    // stress = am.modifyDualInternalVariablesVector(stress,
    // this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, moment);
    return moment;
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountC() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return repr.getCm().mountC(am, this.getMaterial(), repr.getConstitutiveVariables());
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCs() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return repr.getCm().mountCs(am, this.getMaterial(), repr.getConstitutiveVariables());
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix mountCt() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return repr.getCm().mountCt(am, this.getMaterial(), repr.getConstitutiveVariables());
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, null);
  }

  /** {@inheritDoc} */
  @Override
  public IMatrix nonLinearInternalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyNonLinearInternalVariablesOperator(b, null);
  }

  /** {@inheritDoc} */
  @Override
  public void init() {
    Representation repr = this.getRepresentation();
    repr.init();
    repr.getCm().init(repr.getPreviousVariables(), repr.getConstitutiveVariables(), repr.getAnalysisModel(),
        this.getMaterial());
    repr.getConstitutiveVariables().put(Degeneration.IVAR,
        new IVector(repr.getAnalysisModel().getNumberOfInternalVariables()));
    repr.getConstitutiveVariables().put(Degeneration.DIVAR,
        new IVector(repr.getAnalysisModel().getNumberOfDualInternalVariables()));
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    return true;
  }

  /** {@inheritDoc} */
  public void setDegenerationValues(HashMap<String, Double> map) {

  }

  /** {@inheritDoc} */
  @Override
  public Object clone() throws CloneNotSupportedException {
    NonLinearPrescribedDegeneration pdg = new NonLinearPrescribedDegeneration();
    pdg.setLabel(this.getLabel());
    pdg.setOriginalLabel(this.getOriginalLabel());
    pdg.setRepresentation(this.getRepresentation());
    pdg.setMaterialPoints(this.getMaterialPoints());
    pdg.setMaterial(this.getMaterial());
    return pdg;
  }

}
