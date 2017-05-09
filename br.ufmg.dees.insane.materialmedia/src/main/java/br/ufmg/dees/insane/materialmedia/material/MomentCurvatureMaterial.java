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
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.MomentCurvatureLaw;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing moment curvature material.
 * 
 * @author Leandro Mota Peres, Roque Pitangueira, Samuel Penna
 * @since September 2013
 */
public class MomentCurvatureMaterial extends Material implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * law of EA coefficient in axial direction.
   */
  private MomentCurvatureLaw lawEA;

  /**
   * law of GAy coefficient in y direction.
   */
  private MomentCurvatureLaw lawGAy;

  /**
   * law of GAy coefficient in z direction.
   */
  private MomentCurvatureLaw lawGAz;

  /**
   * law of GJ coefficient.
   */
  private MomentCurvatureLaw lawGJ;

  /**
   * law of EI coefficient in y direction.
   */
  private MomentCurvatureLaw lawEIy;

  /**
   * law of EI coefficient in z direction.
   */
  private MomentCurvatureLaw lawEIz;

  /**
   * Construtor da classe.
   */
  public MomentCurvatureMaterial() {
    this.setLabel("MomentCurvatureMaterial");
    this.setMaterialValues(new HashMap<String, Double>());
  }

  @Override
  public IMatrix getPt() {
    IMatrix pt = new IMatrix(6, 6);
    if (this.getLawEA() != null) {
      pt.setElement(0, 0, this.getLawEA().getTangentModulus(0.0));
    }
    if (this.getLawEIy() != null) {
      pt.setElement(1, 1, this.getLawEIy().getTangentModulus(0.0));
    }
    if (this.getLawEIz() != null) {
      pt.setElement(2, 2, this.getLawEIz().getTangentModulus(0.0));
    }
    if (this.getLawGAy() != null) {
      pt.setElement(3, 3, this.getLawGAy().getTangentModulus(0.0));
    }
    if (this.getLawGAz() != null) {
      pt.setElement(4, 4, this.getLawGAz().getTangentModulus(0.0));
    }
    if (this.getLawGJ() != null) {
      pt.setElement(5, 5, this.getLawGJ().getTangentModulus(0.0));
    }
    return pt;
  }

  @Override
  public IMatrix getPt(IMatrix e) {
    
    // The pt(2x2) option was added by João Felipe in 07/05/2017, in order to account for
    // physically-geometrically nonlinear analysis of plane frames. A more robust solution
    // would be checking the generalized stress-strain laws that each element possess.
    IMatrix pt;
    if (e.getNumCol() == 2) {
      pt = new IMatrix(2, 2);
      if (this.getLawEA() != null) {
        pt.setElement(0, 0, this.getLawEA().getSecantModulus(e.getElement(0, 0)));
      }
      if (this.getLawEIz() != null) {
        pt.setElement(1, 1, this.getLawEIz().getSecantModulus(e.getElement(1, 1)));
      }
    } else {
      pt = new IMatrix(6, 6);
      if (this.getLawEA() != null) {
        pt.setElement(0, 0, this.getLawEA().getTangentModulus(e.getElement(0, 0)));
      }
      if (this.getLawEIy() != null) {
        pt.setElement(1, 1, this.getLawEIy().getTangentModulus(e.getElement(4, 4)));
      }
      if (this.getLawEIz() != null) {
        pt.setElement(2, 2, this.getLawEIz().getTangentModulus(e.getElement(5, 5)));
      }
      if (this.getLawGAy() != null) {
        pt.setElement(3, 3, this.getLawGAy().getTangentModulus(e.getElement(1, 1)));
      }
      if (this.getLawGAz() != null) {
        pt.setElement(4, 4, this.getLawGAz().getTangentModulus(e.getElement(2, 2)));
      }
      if (this.getLawGJ() != null) {
        pt.setElement(5, 5, this.getLawGJ().getTangentModulus(e.getElement(3, 3)));
      }
    }
    return pt;
  }

  @Override
  public IMatrix getPs() {
    IMatrix ps = new IMatrix(6, 6);
    if (this.getLawEA() != null) {
      ps.setElement(0, 0, this.getLawEA().getSecantModulus(0.0));
    }
    if (this.getLawEIy() != null) {
      ps.setElement(1, 1, this.getLawEIy().getSecantModulus(0.0));
    }
    if (this.getLawEIz() != null) {
      ps.setElement(2, 2, this.getLawEIz().getSecantModulus(0.0));
    }
    if (this.getLawGAy() != null) {
      ps.setElement(3, 3, this.getLawGAy().getSecantModulus(0.0));
    }
    if (this.getLawGAz() != null) {
      ps.setElement(4, 4, this.getLawGAz().getSecantModulus(0.0));
    }
    if (this.getLawGJ() != null) {
      ps.setElement(5, 5, this.getLawGJ().getSecantModulus(0.0));
    }

    return ps;
  }

  @Override
  public IMatrix getPs(IMatrix e) {
    
    // The ps(2x2) option was added by João Felipe in 07/05/2017, in order to account for
    // physically-geometrically nonlinear analysis of plane frames. A more robust solution
    // would be checking the generalized stress-strain laws that each element possess.
    
    IMatrix ps;
    
    if (e.getNumCol() == 2) {
      ps = new IMatrix(2, 2);
      if (this.getLawEA() != null) {
        ps.setElement(0, 0, this.getLawEA().getSecantModulus(e.getElement(0, 0)));
      }
      if (this.getLawEIz() != null) {
        ps.setElement(1, 1, this.getLawEIz().getSecantModulus(e.getElement(1, 1)));
      }
    } else {
      ps = new IMatrix(6, 6);
      if (this.getLawEA() != null) {
        ps.setElement(0, 0, this.getLawEA().getSecantModulus(e.getElement(0, 0)));
      }
      if (this.getLawEIy() != null) {
        ps.setElement(1, 1, this.getLawEIy().getSecantModulus(e.getElement(4, 4)));
      }
      if (this.getLawEIz() != null) {
        ps.setElement(2, 2, this.getLawEIz().getSecantModulus(e.getElement(5, 5)));
      }
      if (this.getLawGAy() != null) {
        ps.setElement(3, 3, this.getLawGAy().getSecantModulus(e.getElement(1, 1)));
      }
      if (this.getLawGAz() != null) {
        ps.setElement(4, 4, this.getLawGAz().getSecantModulus(e.getElement(2, 2)));
      }
      if (this.getLawGJ() != null) {
        ps.setElement(5, 5, this.getLawGJ().getSecantModulus(e.getElement(3, 3)));
      }
    }
    return ps;
  }

  /**
   * @return GJ coefficient.
   */
  public MomentCurvatureLaw getLawGJ() {
    return lawGJ;
  }

  /**
   * @param lawGJ law.
   */
  public void setLawGJ(MomentCurvatureLaw lawGJ) {
    this.lawGJ = lawGJ;
  }

  /**
   * @return GAy coefficient.
   */
  public MomentCurvatureLaw getLawGAy() {
    return lawGAy;
  }

  /**
   * @param lawGAy law.
   */
  public void setLawGAy(MomentCurvatureLaw lawGAy) {
    this.lawGAy = lawGAy;
  }

  /**
   * @return GAz coefficient.
   */
  public MomentCurvatureLaw getLawGAz() {
    return lawGAz;
  }

  /**
   * @param lawGAz law.
   */
  public void setLawGAz(MomentCurvatureLaw lawGAz) {
    this.lawGAz = lawGAz;
  }

  /**
   * @return EIy coefficient.
   */
  public MomentCurvatureLaw getLawEIy() {
    return lawEIy;
  }

  /**
   * @param lawEIy law.
   */
  public void setLawEIy(MomentCurvatureLaw lawEIy) {
    this.lawEIy = lawEIy;
  }

  /**
   * @return EIz coefficient.
   */
  public MomentCurvatureLaw getLawEIz() {
    return lawEIz;
  }

  /**
   * @param lawEIz law.
   */
  public void setLawEIz(MomentCurvatureLaw lawEIz) {
    this.lawEIz = lawEIz;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel constModel, AnalysisModel am) {
    // TODO Auto-generated method stub
    return false;
  }

  /**
   * @return lawEAPositive
   */
  public MomentCurvatureLaw getLawEA() {
    return lawEA;
  }

  /**
   * @param lawEA lawEA
   */
  public void setLawEA(MomentCurvatureLaw lawEA) {
    this.lawEA = lawEA;
  }

}
