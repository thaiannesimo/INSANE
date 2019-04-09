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

package br.ufmg.dees.insane.predefinedmodels.meshing;

import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

/** */
public class Mesh {

  public static final String CONSTANT = "ImConstE";
  public static final String LINEAR = "ImLE";
  public static final String QUADRATIC = "ImQE";
  public static final String CELL_WITH_EMBEDDED_DISCONT = "ImCellwEmbDiscont";
  
  public static final String CONSTANT2 = "ImConstE2";
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS = "ImCellwEmbDiscontLinearDispl";
  
  public static final String LINEAR_CELL = "ImLC";
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL = "ImCellwEmbDiscontLinearCell";

  public static final String TRIANGULAR = "TRIANG";
  public static final String QUADRILATERAL = "QUAD";
  public static final String NONE = "";

  public static final String AS_DEFINED_BY_MODEL = "aDbM";

  // -------------------------------------------------------------------------

  public static final StringPointValues SPV_OO = new StringPointValues();
  public static final StringPointValues SPV_OC = new StringPointValues();
  public static final StringPointValues SPV_CC = new StringPointValues();
  public static final StringPointValues SPV_CO = new StringPointValues();

  // -------------------------------------------------------------------------

  public static final BooleanPointValues BPV_F = new BooleanPointValues();
  public static final BooleanPointValues BPV_T = new BooleanPointValues();

  // -------------------------------------------------------------------------

  public static final BooleanPointValues BPV_FF = new BooleanPointValues();
  public static final BooleanPointValues BPV_FT = new BooleanPointValues();
  public static final BooleanPointValues BPV_TT = new BooleanPointValues();
  public static final BooleanPointValues BPV_TF = new BooleanPointValues();

  // -------------------------------------------------------------------------

  public static final BooleanPointValues BPV_FFF = new BooleanPointValues();
  public static final BooleanPointValues BPV_FFT = new BooleanPointValues();
  public static final BooleanPointValues BPV_FTT = new BooleanPointValues();
  public static final BooleanPointValues BPV_TTT = new BooleanPointValues();
  public static final BooleanPointValues BPV_TTF = new BooleanPointValues();
  public static final BooleanPointValues BPV_TFF = new BooleanPointValues();
  public static final BooleanPointValues BPV_FTF = new BooleanPointValues();
  public static final BooleanPointValues BPV_TFT = new BooleanPointValues();

  // -------------------------------------------------------------------------

  /**  */
  public static void init() {

    BPV_F.getBooleanPointValue().clear();
    BPV_F.addPointValue(false);
    BPV_T.getBooleanPointValue().clear();
    BPV_T.addPointValue(true);

    BPV_FF.getBooleanPointValue().clear();
    BPV_FF.addPointValue(false);
    BPV_FF.addPointValue(false);
    BPV_FT.getBooleanPointValue().clear();
    BPV_FT.addPointValue(false);
    BPV_FT.addPointValue(true);

    BPV_TT.getBooleanPointValue().clear();
    BPV_TT.addPointValue(true);
    BPV_TT.addPointValue(true);
    BPV_TF.getBooleanPointValue().clear();
    BPV_TF.addPointValue(true);
    BPV_TF.addPointValue(false);

    BPV_FFF.getBooleanPointValue().clear();
    BPV_FFF.addPointValue(false);
    BPV_FFF.addPointValue(false);
    BPV_FFF.addPointValue(false);
    BPV_FFT.getBooleanPointValue().clear();
    BPV_FFT.addPointValue(false);
    BPV_FFT.addPointValue(false);
    BPV_FFT.addPointValue(true);
    BPV_FTT.getBooleanPointValue().clear();
    BPV_FTT.addPointValue(false);
    BPV_FTT.addPointValue(true);
    BPV_FTT.addPointValue(true);

    BPV_TTT.getBooleanPointValue().clear();
    BPV_TTT.addPointValue(true);
    BPV_TTT.addPointValue(true);
    BPV_TTT.addPointValue(true);
    BPV_TTF.getBooleanPointValue().clear();
    BPV_TTF.addPointValue(true);
    BPV_TTF.addPointValue(true);
    BPV_TTF.addPointValue(false);
    BPV_TFF.getBooleanPointValue().clear();
    BPV_TFF.addPointValue(true);
    BPV_TFF.addPointValue(false);
    BPV_TFF.addPointValue(false);

    BPV_FTF.getBooleanPointValue().clear();
    BPV_FTF.addPointValue(false);
    BPV_FTF.addPointValue(true);
    BPV_FTF.addPointValue(false);
    BPV_TFT.getBooleanPointValue().clear();
    BPV_TFT.addPointValue(true);
    BPV_TFT.addPointValue(false);
    BPV_TFT.addPointValue(true);

  }

  /**
   * @param restrains A BooleanPointValues.
   * @return A BooleanPointValues.
   */
  public static BooleanPointValues getElementNodeTractionPrescriptonStatus(BooleanPointValues restrains) {

    if (restrains == BPV_F) {
      return BPV_T;
    }
    if (restrains == BPV_T) {
      return BPV_F;
    }

    if (restrains == BPV_FF) {
      return BPV_TT;
    }
    if (restrains == BPV_FT) {
      return BPV_TF;
    }
    if (restrains == BPV_TT) {
      return BPV_FF;
    }
    if (restrains == BPV_TF) {
      return BPV_FT;
    }

    if (restrains == BPV_FFF) {
      return BPV_TTT;
    }
    if (restrains == BPV_FFT) {
      return BPV_TTF;
    }
    if (restrains == BPV_FTT) {
      return BPV_TFF;
    }
    if (restrains == BPV_TTT) {
      return BPV_FFF;
    }
    if (restrains == BPV_TTF) {
      return BPV_FFT;
    }
    if (restrains == BPV_TFF) {
      return BPV_FTT;
    }
    if (restrains == BPV_FTF) {
      return BPV_TFT;
    }
    if (restrains == BPV_TFT) {
      return BPV_FTF;
    }

    System.out.print("\nError defining traction prescription status.\n\n");

    throw new UnsupportedOperationException();

  }

}
