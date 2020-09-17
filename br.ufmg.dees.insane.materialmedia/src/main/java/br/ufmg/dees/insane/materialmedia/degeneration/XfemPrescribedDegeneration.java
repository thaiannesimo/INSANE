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
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * XfemPrescribedDegeneration.
 * @author Kelson Wolff
 */
public class XfemPrescribedDegeneration extends PrescribedDegeneration {

  private static final long serialVersionUID = 1L;

  /**
   * The position of this Degeneration with regard to crack segment. If position = 1 this Degeneration is ABOVE crack.
   * If position = -1 this Degeneration is BELOW crack. If position = 0 this Degeneration is ON crack.
   */
  private int position;
  private boolean isPickedForCrackDirectionComputation;

  /**
   * Constructor.
   */
  public XfemPrescribedDegeneration() {
    // TODO Auto-generated constructor stub
    this.position = 2;
    this.isPickedForCrackDirectionComputation = false;
  }

  /**
   * Gets the position of this Degeneration with regard to crack segment. If position = 1 this Degeneration is ABOVE
   * crack. If position = -1 this Degeneration is BELOW crack. If position = 0 this Degeneration is ON crack.
   * @return the position
   */
  public int getPosition() {
    return position;
  }

  /**
   * Sets the position of this Degeneration with regard to crack segment. If position = 1 this Degeneration is ABOVE
   * crack. If position = -1 this Degeneration is BELOW crack. If position = 0 this Degeneration is ON crack.
   * @param position the position to set
   */
  public void setPosition(int position) {
    this.position = position;
  }

  /**
   * isPickedForCrackDirectionComputation.
   * @return true or false.
   */
  public boolean isPickedForCrackDirectionComputation() {
    return isPickedForCrackDirectionComputation;
  }

  /**
   * setPickedForCrackDirectionComputation.
   * @param isPickedForCrackDirectionComputation true or false.
   */
  public void setPickedForCrackDirectionComputation(boolean isPickedForCrackDirectionComputation) {
    this.isPickedForCrackDirectionComputation = isPickedForCrackDirectionComputation;
  }

  /*
   * (non-Javadoc)
   * @see br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration#clone ()
   */
  @Override
  public Object clone() throws CloneNotSupportedException {
    // TODO Auto-generated method stub
    XfemPrescribedDegeneration pdg = new XfemPrescribedDegeneration();
    pdg.setLabel(this.getLabel());
    pdg.setOriginalLabel(this.getOriginalLabel());
    pdg.setRepresentation(this.getRepresentation());
    pdg.setMaterialPoints(this.getMaterialPoints());
    pdg.setArea(this.getArea());
    pdg.setFormFactorY(this.getFormFactorY());
    pdg.setFormFactorZ(this.getFormFactorZ());
    pdg.setHeight(this.getHeight());
    pdg.setIx(this.getIx());
    pdg.setIy(this.getIy());
    pdg.setIz(this.getIz());
    pdg.setMaterial(this.getMaterial());
    pdg.setThickness(this.getThickness());
    pdg.setPosition(this.getPosition());
    return pdg;
  }

  /*
   * (non-Javadoc)
   * @see br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration# mountC()
   */
  @Override
  public IMatrix mountC() throws Exception {
    // TODO Auto-generated method stub
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    return am.modifyDualInternalVariablesOperator(repr.getCm().mountC(am, this.getMaterial(), repr.getConstitutiveVariables()), this.getGeometricProperties());
  }

}
