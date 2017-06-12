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

package br.ufmg.dees.insane.model.bemmodel.integration;

import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.BL1;
import br.ufmg.dees.insane.model.femmodel.shape.BT3;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.HashMap;

/**
 * An interface for singular integration classes.
 * @author Filipe Emanuel
 * @since August 2012
 */
public abstract class BemIntegrator {

  public static final String REGULAR = "REGULAR";
  public static final String WEAKLY_SINGULAR = "WEAKLY_SINGULAR";
  public static final String STRONGLY_SINGULAR = "STRONGLY_SINGULAR";
  public static final String HYPER_SINGULAR = "STRONGLY_SINGULAR";

  /**
   * Evaluate BEM integrations.
   * @param key An id key tag for which kernel to integrate.
   * @param e The element to be integrated.
   * @param cp The collocation node.
   * @param fs The fundamental solution.
   * @return A matrix with the integration coefficients for the given e, cp, fs and key.
   */
  public abstract IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs);

  /**
   * Evaluate BEM integrations.
   * @param coefficientsMap A hash map to hold the integration coefficients.
   * @param kernelKey The string of the current kernel.
   * @param kernelToIntegrate A int[] with the kernel to be integrated.
   * @param e The element to be integrated.
   * @param cp The collocation node.
   * @param fs The fundamental solution.
   */
  public void integrate(HashMap<String, IMatrix> coefficientsMap, String kernelKey, int[] kernelToIntegrate, BemElement e, BemNode cp, FundamentalSolution fs) {
    coefficientsMap.put(kernelKey, integrate(kernelToIntegrate[0], e, cp, fs));
  }

  /**
   * Returns an adequate instance of BemIntegrator for the given parameters.
   * @param key A fundamental solution key.
   * @param be A BemElement.
   * @return An adequate instance of BemIntegrator for the given parameters.
   */
  public static BemIntegrator createInstance(int key, BemElement be) {

    int order = ((BemProblemDriver) be.getProblemDriver()).getFundamentalSolution().getKernelSingularityOrder(key);

    int domain = be.getAnalysisModel().getDominion();
    int nNaturalCoords = be.getShape().getNumberOfNaturalCoords();

    String singularity = getElementIntegrationSingularity(order, nNaturalCoords);

    if (nNaturalCoords == 0) {
      return null;
    }

    if (singularity.equals(REGULAR)) {
      return new BemRegularIntegrator();
    }

    if (singularity.equals(WEAKLY_SINGULAR)) {
      switch (nNaturalCoords) {
        case 1:

          if (be.getShape() instanceof BL1) {
            return new BemAnalyticalIntegrator();
          } else {
            return new Weakly1DHuang();
          }

        case 2:

          if (be.getShape() instanceof BT3) {
            return new Weakly2DTriangularElements();
          } else {
            return new Weakly2D3DLachatWatson();
          }

        case 3:
          return new Weakly2D3DLachatWatson();
        default:
          throw new UnsupportedOperationException("Error defining singular integration technique.");
      }
    }

    if (singularity.equals(STRONGLY_SINGULAR)) {
      switch (domain) {

        case 2:
          switch (nNaturalCoords) {
            case 1:

              if (be.getShape() instanceof BL1) {
                return new BemAnalyticalIntegrator();
              } else {
                return new Strongly1DGuiggianiCasalini();
              }

            case 2:

              if (be.getShape() instanceof BT3) {
                return new Strongly2DTriangularElements();
              } else {
                return new Strongly2D3DGaoDavies();
              }

            default:
              throw new UnsupportedOperationException("Error defining singular integration technique.");
          }

        case 3:
          switch (nNaturalCoords) {
            case 1:
              return new Strongly1DGuiggianiCasalini();
            case 2:
              return new Strongly2DGuiggianiGigante();
            case 3:
              return new Strongly2D3DGaoDavies();
            default:
              throw new UnsupportedOperationException("Error defining singular integration technique.");
          }
        default:
          throw new UnsupportedOperationException("Error defining singular integration technique: Undefined domain.");
      }
    }

    if (singularity.equals(HYPER_SINGULAR)) {
      return null;
    }

    throw new UnsupportedOperationException("Error defining singular integration technique: Undefined type of singularity.");

  }

  /**
   * Returns the singularity classification for the given fundamental solution singularity order and integration domain.
   * @param order The fundamental solution singularity order.
   * @param nNaturalCoords Number of natural coordinates used for element discretization.
   * @return The singularity classification order.
   */
  private static String getElementIntegrationSingularity(int order, int nNaturalCoords) {

    String sing = null;

    switch (nNaturalCoords) {
      case 0: // (* Singular integration not defined for one node elements. *)
        break;
      case 1:
        switch (order) {
          case 0:
            sing = BemIntegrator.REGULAR;
            break;
          case 1:
            sing = BemIntegrator.WEAKLY_SINGULAR;
            break;
          case 2:
            sing = BemIntegrator.STRONGLY_SINGULAR;
            break;
          case 3:
            sing = BemIntegrator.HYPER_SINGULAR;
            break;
          default:
            throw new UnsupportedOperationException("Undefined type of singularity.");
        }
        break;
      case 2:
        switch (order) {
          case 0:
            sing = BemIntegrator.REGULAR;
            break;
          case 1:
            sing = BemIntegrator.WEAKLY_SINGULAR;
            break; // yet to check!
          case 2:
            sing = BemIntegrator.WEAKLY_SINGULAR;
            break;
          case 3:
            sing = BemIntegrator.STRONGLY_SINGULAR;
            break;
          case 4:
            sing = BemIntegrator.HYPER_SINGULAR;
            break;
          default:
            throw new UnsupportedOperationException("Undefined type of singularity.");
        }
        break;
      case 3:
        switch (order) {
          case 0:
            sing = BemIntegrator.REGULAR;
            break;
          case 3:
            sing = BemIntegrator.WEAKLY_SINGULAR;
            break;
          case 4:
            sing = BemIntegrator.STRONGLY_SINGULAR;
            break;
          default:
            throw new UnsupportedOperationException("Undefined type of singularity.");
        }
        break;
      default:
        throw new UnsupportedOperationException("Too many natural coordinates.");
    }

    return sing;

  }

}