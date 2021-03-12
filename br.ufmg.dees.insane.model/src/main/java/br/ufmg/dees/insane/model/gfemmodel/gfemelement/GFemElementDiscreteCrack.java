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

package br.ufmg.dees.insane.model.gfemmodel.gfemelement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.CrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class representing a generalized finite element method.
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class GFemElementDiscreteCrack extends GFemElement {

  private static final long serialVersionUID = 1L;
  
  private ArrayList<Element> neighborhood = new ArrayList<Element>();
  
  private HashMap<String, ArrayList<Degeneration>> cracksIntegrationPoints = new HashMap<String, ArrayList<Degeneration>>();
  

  /** DiscontinuityType. */
  private String discontinuityType;

  /**
   * Inits this element.
   */
  public void init() {
    super.init();
  }

  @Override
  public void update() {
    super.update();
    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(cracksIntegrationPoints.keySet());
    for (int i = 0; i < keys.size(); i++) {
      ListIterator<Degeneration> mps = cracksIntegrationPoints.get(keys.get(i)).listIterator();
      while (mps.hasNext()) {
        Degeneration degeneration = mps.next();
        degeneration.update();
      }
    }
  }
  
  
  /**
   * Returns the cracksIntegrationPoints.
   * @return the cracksIntegrationPoints
   */
  public HashMap<String, ArrayList<Degeneration>> getCracksIntegrationPoints() {
    return cracksIntegrationPoints;
  }

  /**
   * Returns the normal and tangential displacements associated with separation of the surfaces of the crack in analysis
   * at provided point. Note: The normal and tangential displacements are computed in a local system coordinates
   * relative to normal and tangential direction, respectively, of the crack surface.
   * @param p The provided point, in local coordinates of this element, located at crack line domain.
   * @param crackLabel The label of the crack in analysis.
   * @return The normal and tangential displacements associated with separation of the surfaces of the analyzed crack at
   *         provided point.
   */
  public IVector getCrackOpening(double[] p, String crackLabel, String discontinuityType) {
    IMatrix cN = this.getCartesianNodalCoordsMatrix();
    IMatrix localDerivates = ((EnrichedShape) this.getShape()).getOriginalShape().getDerivedShapeFunction(p, cN);
    IVector shape = ((EnrichedShape) this.getShape()).getOriginalShape().getShapeFunction(p, cN);
    IMatrix n = this.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);

    IVector crackDofs = new IVector(n.getNumCol());

    int dominion = this.getAnalysisModel().getDominion();

    PointValues dofLabels;
    PointValues degreesOfFreedom;
    for (int i = 0; i < this.getIncidence().size(); i++) {
      dofLabels = this.getIncidence().get(i).getNode().getNodeValues(Node.DOF_LABELS);
      degreesOfFreedom = this.getIncidence().get(i).getNode().getNodeValues(Node.STATE_VARIABLE);
      int k = 0;
      for (int j = 0; j < dofLabels.getSize(); j++) {
        if (dofLabels.getStringPointValue(j).contains("-" + crackLabel + "-")) {
          crackDofs.setElement(dominion * i + k, degreesOfFreedom.getDoublePointValue(j));
          k++;
        }
      }
    }

    final IVector globalDisplacements = n.mul(crackDofs);
    IPoint3d pIni = null;
    IPoint3d pFin = null;
    if (discontinuityType.equals("DiscontinuityByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
    } else if (discontinuityType.equals("crackgrowthByGFEM")) {
      pIni = (IPoint3d) this.getElementValues(crackLabel + "-" + CrackGrowthByGfem.ELM_FIRST_POINT);
      pFin = (IPoint3d) this.getElementValues(crackLabel + "-" + CrackGrowthByGfem.ELM_SECOND_POINT);
    }

    IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    double scale = 1.0 / crackOrientation.norm();
    crackOrientation.scale(scale);

    // The transformation matrix of the global system (XYZ) to the crack local
    // system (normal x tangential).
    IMatrix l = new IMatrix(dominion, dominion);
    if (dominion == 2) {
      double cos = crackOrientation.getElement(1);
      double sin = -crackOrientation.getElement(0);
      l.setElement(0, 0, cos);
      l.setElement(0, 1, sin);
      l.setElement(1, 0, -sin);
      l.setElement(1, 1, cos);
    } else {
      throw new UnsupportedOperationException("Operation not supported");
    }

    IVector localDisplacements = l.mul(globalDisplacements);

    return localDisplacements;
  }

  public String getDiscontinuityType() {
    return discontinuityType;
  }

  public void setDiscontinuityType(String discontinuityType) {
    this.discontinuityType = discontinuityType;
  }

  public ArrayList<Element> getNeighborhood() {
    return neighborhood;
  }

  public void setNeighborhood(ArrayList<Element> neighborhood) {
    this.neighborhood = neighborhood;
  }

}