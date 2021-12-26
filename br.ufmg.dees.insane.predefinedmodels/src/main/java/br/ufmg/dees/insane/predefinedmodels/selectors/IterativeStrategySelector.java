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

package br.ufmg.dees.insane.predefinedmodels.selectors;

import br.ufmg.dees.insane.predefinedmodels.main.SolverPreDefinedModel;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativestrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativestrategy.StrainControl;
import br.ufmg.dees.insane.solution.iterativestrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.solveradapter.BemSolverAdapter;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * IterativeStrategySelector class.
 */
public class IterativeStrategySelector {

  public static final String NONE = "NONE";
  public static final String LOAD_CONTROL = "LC";
  public static final String DISPLACEMENT_CONTROL = "DC";

  public static final String GENERALIZED_DISPLACEMENT_CONTROL = "GDC";
  public static final String CYLINDRICAL_ARC_LENGTH_CONTROL = "CALC";
  public static final String INITIAL_ORTHOGONAL_ARC_LENGTH_CONTROL = "IOALC";
  public static final String UPDATE_ORTHOGONAL_ARC_LENGTH_CONTROL = "UOALC";
  
  public static final String STRAIN_CONTROL = "SC";

  /**
   * setUplIterativeStrategy.
   * @param loadFactor A double.
   * @param solution A StaticEquilibriumPath.
   */
  public static void setUplIterativeStrategy(double loadFactor, StaticEquilibriumPath solution) {

    IterativeStrategy[] its = new IterativeStrategy[1];

    // Por que loadFactor / numMaxSteps????  -- rps
    
    if (SolverPreDefinedModel.getIterativeStrategy().equals(LOAD_CONTROL)) {
      its[0] = new LoadControl(loadFactor / solution.getNumMaxSteps());
    }

    if (SolverPreDefinedModel.getIterativeStrategy().equals(GENERALIZED_DISPLACEMENT_CONTROL)) {
      its[0] = new GeneralizedDisplacementControl(loadFactor / solution.getNumMaxSteps());
    }

    if (SolverPreDefinedModel.getIterativeStrategy().equals(CYLINDRICAL_ARC_LENGTH_CONTROL)) {
      its[0] = new CilindricalArcLengthControl(loadFactor / solution.getNumMaxSteps());
    }

    if (SolverPreDefinedModel.getIterativeStrategy().equals(INITIAL_ORTHOGONAL_ARC_LENGTH_CONTROL)) {
      its[0] = new InitialOrthogonalArcLengthControl(loadFactor / solution.getNumMaxSteps());
    }

    if (SolverPreDefinedModel.getIterativeStrategy().equals(UPDATE_ORTHOGONAL_ARC_LENGTH_CONTROL)) {
      its[0] = new UpdateOrthogonalArcLengthControl(loadFactor / solution.getNumMaxSteps());
    }
    
    solution.setIterativeStrategy(its);

  }

  /**
   * setUpDisplacementControlIterativeStrategy.
   * @param dispTotalFactor A double.
   * @param nodeControl A String.
   * @param directionControl An int.
   * @param solution A StaticEquilibriumPath.
   */
  public static void setUpDisplacementControlIterativeStrategy(double dispTotalFactor, String nodeControl, int directionControl, StaticEquilibriumPath solution) {

    IterativeStrategy[] its = new IterativeStrategy[1];
    its[0] = new DisplacementControl(dispTotalFactor / solution.getNumMaxSteps(), nodeControl, directionControl);
    solution.setIterativeStrategy(its);

  }

  /**
   * setUpDisplacementControlIterativeStrategy.
   * @param solution A StaticEquilibriumPath.
   * @param params A Double[].
   */
  public static void setUpDisplacementControlIterativeStrategy(StaticEquilibriumPath solution, Double[] params) {

    String nodeControl = params[0].toString().split("\\.")[0];
    int directionControl = params[1].intValue();
    double dispTotalFactor = params[2];
    IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);

  }
  
/**
 * setUpDisplacementControlIterativeStrategy2 (alternative)
 * @param solution A StaticEquilibriumPath.
 * @param nodeControl A String with node control label
 * @param directionControl An int
 * @param dispTotalFactor A Double
 */
  public static void setUpDisplacementControlIterativeStrategy(StaticEquilibriumPath solution, String nodeControl, int directionControl, Double dispTotalFactor) {

    IterativeStrategySelector.setUpDisplacementControlIterativeStrategy(dispTotalFactor, nodeControl, directionControl, solution);

  }

  /**
   * setUpStrainControlIterativeStrategy.
   * @param strainTotalFactor A double.
   * @param nodeControl A String.
   * @param mC An IVector.
   * @param solution A StaticEquilibriumPath.
   */
  public static void setUpStrainControlIterativeStrategy(double strainTotalFactor, String nodeControl, IVector mC, StaticEquilibriumPath solution) {

    IterativeStrategy[] its = new IterativeStrategy[1];
    its[0] = new StrainControl(strainTotalFactor / solution.getNumMaxSteps(), nodeControl, mC);
    solution.setIterativeStrategy(its);

  }

  /**
   * setUpStrainControlIterativeStrategy.
   * @param solution A StaticEquilibriumPath.
   * @param params A Double[].
   */
  public static void setUpStrainControlIterativeStrategy(StaticEquilibriumPath solution, Double[] params) {

    String nodeControl = params[0].toString().split("\\.")[0];
    double strainTotalFactor = params[1];
    IVector mC = new IVector(params.length - 2);
    for (int i = 2; i < params.length; i++) {
      mC.setElement(i - 2, params[i]);
    }
    IterativeStrategySelector.setUpStrainControlIterativeStrategy(strainTotalFactor, nodeControl, mC, solution);

  }

  /**
   * setUpJumpStartValue.
   * @param elasticFactor A double.
   * @param solution A StaticEquilibriumPath.
   */
  public static void setUpJumpStartValue(double elasticFactor, StaticEquilibriumPath solution) {

    double originalTotalFactor = solution.getIterativeStrategy()[0].getLoadFactor() * solution.getNumMaxSteps();
    BemSolverAdapter bsa = (BemSolverAdapter) solution.getStep().getSolverAdapter();
    bsa.setJumpElasticPart(true);
    bsa.setOriginalTotalFactor(originalTotalFactor);
    bsa.setElasticFactor(elasticFactor);

  }

}