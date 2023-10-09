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

package br.ufmg.dees.insane.model.modeldatamanager;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.ContinuousDiscontinuousApproach;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a spatial average applied to nonLocalModels, mfreeModels, xfemModel, gfemModels etc with phase distinction.
 * @author Matheus Moreno Fortes
 * @since October 2023 (09/10/2023)
 */
public class NonLocalDataManagerWithPhaseDistinction extends ModelDataManager {

  private double dimL;
  private double dimLNode = dimL;

  /**
   * The constructor of this class..
   */
  public NonLocalDataManagerWithPhaseDistinction() {

  }

  /**
   * The constructor of this class.
   * @param model fem model.
   */
  public NonLocalDataManagerWithPhaseDistinction(FemModel model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {
    // computing the nonlocal domain of each degeneration.
    ListIterator<Element> elms = this.getModel().getElementsList().listIterator();
    while (elms.hasNext()) {
      Element elm = elms.next();

      ListIterator<Degeneration> elmDgs = elm.getDegenerations().listIterator();
      while (elmDgs.hasNext()) {
        Degeneration current = elmDgs.next();
        IPoint3d o = current.getRepresentation().getCartesianCoords();
        ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();

        ListIterator<Element> it = this.getModel().getElementsList().listIterator();
        while (it.hasNext()) {
          Element aux = it.next();
          ListIterator<Degeneration> itdg = aux.getDegenerations().listIterator();
          while (itdg.hasNext()) {
            Degeneration dgn = itdg.next();
            IPoint3d s = dgn.getRepresentation().getCartesianCoords();
           // Checking if it is the same material to consider non-local
            if(current.getMaterial().getLabel().equals(dgn.getMaterial().getLabel())) {
                double dist = o.distance(s);
                // Checking the distance
                if (dist < dimL) {
                  nonLocalDomain.add(dgn);
                }
            }     
          }
        }
        current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
        current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN, current.getRepresentation().getCartesianCoords());
      }
    }
  }

  /**
   * Returns the dimL.
   * @return the dimL
   */
  public double getDimL() {
    return dimL;
  }

  /**
   * Sets the dimL.
   * @param dimL the dimL to set
   */
  public void setDimL(double dimL) {
    this.dimL = dimL;
  }
  
  /**
   * Returns the dimLNode.
   * @return the dimLNode
   */
  public double getDimLNode() {
    return dimLNode;
  }

  /**
   * Sets the dimLNode.
   * @param dimL the dimLNode to set
   */
  public void setDimLNode(double dimLNode) {
    this.dimLNode = dimLNode;
  }

}