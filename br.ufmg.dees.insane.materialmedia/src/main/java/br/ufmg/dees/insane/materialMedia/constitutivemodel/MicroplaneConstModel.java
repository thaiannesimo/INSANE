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

package br.ufmg.dees.insane.materialMedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.Line_1D;
import br.ufmg.dees.insane.analysismodel.Line_2D;
import br.ufmg.dees.insane.analysismodel.Line_3D;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PlaneStressMicroplane;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.Material;

import java.io.Serializable;

/**
 * A class representing a MicroplaneConstModel.
 * 
 * @author Jamile Fuina 01/08/2007
 */
public abstract class MicroplaneConstModel extends ConstitutiveModel implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Represents one microplane this constitutive model. */
  public static final String MICROPLANE = "MICROPLANE";

  /** The strain vector of a microplane. */
  public static final String STRAINS = "STRAINS";

  /** The stress vector of a microplane. */
  public static final String STRESS = "STRESS";

  /** The normal vector of a microplane. */
  public static final String NORMAL = "NORMAL";

  /** {@inheritDoc} */
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    if (!(this.isCombinable(am))) {
      throw new AnalysisModelNotValid(this.getLabel() + " and " + am.getLabel());
    }
  }

  /** {@inheritDoc} */
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof PlaneStrain || am instanceof Line_1D || am instanceof Line_2D || am instanceof Line_3D
        || am instanceof Solid || am instanceof Axisymmetric || am instanceof PlaneStressMicroplane
        || am instanceof PlaneStress) {
      return true;
    }
    return false;
  }

  /**
   * Checks the ContinuousPointModel and Material of the constitutiveModel
   * owner, and throws the exception, if necessary.
   * 
   * @param am The ContinuousPointModel to check.
   * @param mat The Material to check.
   * @throws Exception - An exception to the not valid materials
   */
  public void check(ContinuousPointModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (ContinuousPointModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error ContinuousPointModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
    }
  }

  /**
   * Checks the AnalysisModel and Material of the constitutiveModel owner, and
   * throws the exception, if necessary.
   * 
   * @param am The AnalysisModel to check.
   * @param mat The Material to check.
   * @throws Exception - An exception to the not valid materials
   */
  public void check(AnalysisModel am, Material mat) throws Exception {
    try {
      this.check(am);
      this.check(mat);
    } catch (AnalysisModelNotValid e) {
      e.printStackTrace();
      throw new Exception("Error AnalysisModelNotValid: " + e.getLocalizedMessage());
    } catch (MaterialNotValid e) {
      e.printStackTrace();
      throw new Exception("Error MaterialNotValid: " + e.getLocalizedMessage());
    }
  }

}
