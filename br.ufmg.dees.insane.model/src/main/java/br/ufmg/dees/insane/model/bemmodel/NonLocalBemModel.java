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

package br.ufmg.dees.insane.model.bemmodel;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.modeldatamanager.NonLocalDataManager;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a NonLocal FEM model.
 *
 * @author Rodrigo Peixoto.
 * @since January 2017
 * @see BemModel
 **/

public class NonLocalBemModel extends BemModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private DistributionFunction distributionFunction;
  private NonLocalDataManager domain;

  /**
   * (non-Javadoc).
   * 
   * @see br.ufmg.dees.insane.model.bemmodel.BemModel#init()
   */
  public void init() {
    // initializing the model
    super.init();
    // setting the cartesian coords used in nonlocal model.
    ListIterator<Node> nodes = this.getNodesList().listIterator();
    while (nodes.hasNext()) {
      BemNode bn = (BemNode) nodes.next();
      bn.getDgn().getRepresentation().setCartesianCoords(bn.getPoint());
      // setting the averaging function used in nonlocal model.
      bn.getDgn().getRepresentation().setConstitutiveVariables(Degeneration.ALPHA, 
          this.getDistributionFunction());
      // setting the area (or volume) of influence of each node used in nonlocal model.
      bn.getDgn().getRepresentation().setConstitutiveVariables(Degeneration.W, 1.0);
      bn.getDgn().getRepresentation().setConstitutiveVariables(Degeneration.J, 
          this.getNodeVolumeOfInfluence(bn));     
    }
    // initializing the nonlocal domain
    domain = new NonLocalDataManager(this);
    domain.setDimL(distributionFunction.getDimL());
    domain.init();
  }
  
  /**
   * A method to calculate the area (or volume) of influence of a given BemNode.
   * @param bn A BemNode.
   * @return a double with the area (or volume) of influence.
   */
  private double getNodeVolumeOfInfluence(BemNode bn) {
    double volum = 0.0;
    ArrayList<BemElement> elems = this.getNodeActiveInternalElements(bn);
    if (elems.size() != 0) {
      for (int i = 0; i < elems.size(); i++) {
        volum = volum + (elems.get(i).getElementVolume() / elems.get(i).getIncidence().size());
      }
    }   
    return volum;
  }

  /**
   * Return the Alpha.
   * 
   * @return the distributionFunction the Alpha.
   */
  public DistributionFunction getDistributionFunction() {
    return distributionFunction;
  }

  /**
   * Set the Alpha to distributionFunction.
   * 
   * @param distributionFunction the distributionFunction to set
   */
  public void setDistributionFunction(DistributionFunction distributionFunction) {
    this.distributionFunction = distributionFunction;
  }

}
