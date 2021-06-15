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

package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.material.bondlaw.BondLaw;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.material.bondlaw.EligehausenBondLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing Bond Material.
 * @author Saulo Silvestre de Castro
 * @since June 2012
 */
public class BondMaterial extends Material implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * law of slip in the x direction.
   */
  private BondLaw lawX;

  /**
   * law of slip in the y direction.
   */
  private BondLaw lawY;

  /**
   * law of slip in the z direction.
   */
  private BondLaw lawZ;

  /**
   * Constructor.
   */
  public BondMaterial() {
    String label = BondMaterial.class.getSimpleName();
    this.setLabel(label);
    lawX = new EligehausenBondLaw();
    lawY = new EligehausenBondLaw();
    lawZ = new EligehausenBondLaw();
    this.setMaterialValues(new HashMap<String, Double>());
  }

  @Override
  public IMatrix getPt() {
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, this.getLawX().getTangentModulus(0.0));
    pt.setElement(1, 1, this.getLawY().getTangentModulus(0.0));
    pt.setElement(2, 2, this.getLawZ().getTangentModulus(0.0));
    return pt;
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    IMatrix pt = new IMatrix(3, 3);
    pt.setElement(0, 0, this.getLawX().getTangentModulus(e.getElement(0, 0)));
    pt.setElement(1, 1, this.getLawY().getTangentModulus(e.getElement(1, 1)));
    pt.setElement(2, 2, this.getLawZ().getTangentModulus(e.getElement(2, 2)));
    return pt;
  }

  /**
   * Returns pt.
   * @param e e
   * @return pt
   */
  public IVector getPt(IVector e) {
    IVector ps = new IVector(e.getSize());
    ps.setElement(0, this.getLawX().getTangentModulus(e.getElement(0)));

    if (ps.getSize() > 1) {
      ps.setElement(1, this.getLawY().getTangentModulus(e.getElement(1)));
    }
    if (ps.getSize() > 2) {
      ps.setElement(2, this.getLawZ().getTangentModulus(e.getElement(2)));
    }

    return ps;
  }

  @Override
  public IMatrix getPs() {
    IMatrix ps = new IMatrix(3, 3);
    ps.setElement(0, 0, this.getLawX().getSecantModulus(0.0));
    ps.setElement(1, 1, this.getLawY().getSecantModulus(0.0));
    ps.setElement(2, 2, this.getLawZ().getSecantModulus(0.0));
    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    IMatrix ps = new IMatrix(3, 3);
    ps.setElement(0, 0, this.getLawX().getSecantModulus(e.getElement(0, 0)));
    ps.setElement(1, 1, this.getLawY().getSecantModulus(e.getElement(1, 1)));
    ps.setElement(2, 2, this.getLawZ().getSecantModulus(e.getElement(2, 2)));
    return ps;
  }

  /**
   * Returns ps.
   * @param e e
   * @return ps
   */
  public IVector getPs(IVector e) {
    IVector ps = new IVector(e.getSize());
    ps.setElement(0, this.getLawX().getSecantModulus(e.getElement(0)));

    if (ps.getSize() > 1) {
      ps.setElement(1, this.getLawY().getSecantModulus(e.getElement(1)));
    }
    if (ps.getSize() > 2) {
      ps.setElement(2, this.getLawZ().getSecantModulus(e.getElement(2)));
    }

    return ps;
  }

  /**
   * Returns the lawX.
   * @return the lawX
   */
  public BondLaw getLawX() {
    return lawX;
  }

  /**
   * Sets the lawX.
   * @param lawX the lawX to set
   */
  public void setLawX(BondLaw lawX) {
    this.lawX = lawX;
  }

  /**
   * Returns the lawY.
   * @return the lawY
   */
  public BondLaw getLawY() {
    return lawY;
  }

  /**
   * Sets the lawY.
   * @param lawY the lawY to set
   */
  public void setLawY(BondLaw lawY) {
    this.lawY = lawY;
  }

  /**
   * Returns the lawZ.
   * @return the lawZ
   */
  public BondLaw getLawZ() {
    return lawZ;
  }

  /**
   * Sets the lawZ.
   * @param lawZ the lawZ to set
   */
  public void setLawZ(BondLaw lawZ) {
    this.lawZ = lawZ;
  }

  /**
   * Returns a vector with values of tangent modulus for a given vector of slip.
   * @param slip slip.
   * @return Tangent modulus
   */
  public IVector getTangentModulus(IVector slip) {

    IVector tgModulus = new IVector(slip.getSize());

    tgModulus.setElement(0, this.getLawX().getTangentModulus(slip.getElement(0)));

    if (slip.getSize() > 1) {
      tgModulus.setElement(1, this.getLawY().getTangentModulus(slip.getElement(1)));
    }
    if (slip.getSize() > 2) {
      tgModulus.setElement(2, this.getLawZ().getTangentModulus(slip.getElement(2)));
    }

    return tgModulus;
  }

  /**
   * Returns a vector with values of secant modulus for a given vector of slip.
   * @param slip slip
   * @return Secant modulus
   */
  public IVector getSecantModulus(IVector slip) {

    IVector secModulus = new IVector(slip.getSize());

    secModulus.setElement(0, this.getLawX().getSecantModulus(slip.getElement(0)));
    if (slip.getSize() > 1) {
      secModulus.setElement(1, this.getLawY().getSecantModulus(slip.getElement(1)));
    }
    if (slip.getSize() > 2) {
      secModulus.setElement(2, this.getLawZ().getSecantModulus(slip.getElement(2)));
    }
    return secModulus;
  }

  /**
   * Returns a vector with values of stress for a given vector of slip.
   * @param slip slip
   * @return stress
   */
  public IVector getStress(IVector slip) {

    IVector stress = new IVector(slip.getSize());
    stress.setElement(0, this.getLawX().getStress(slip.getElement(0)));
    if (slip.getSize() > 1) {
      stress.setElement(1, this.getLawY().getStress(slip.getElement(1)));
    }
    if (slip.getSize() > 2) {
      stress.setElement(2, this.getLawZ().getStress(slip.getElement(2)));
    }
    return stress;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    return false;
  }

}