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
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a spatial average applied to nonLocalModels for BEM analysis.
 * 
 * @author Rodrigo Peixoto
 * @since January 2017
 */
public class BemNonLocalDataManager extends NonLocalDataManager {

  /**
   * The constructor of this class.
   */
  public BemNonLocalDataManager() {

  }

  /**
   * The constructor of this class.
   * 
   * @param model bemModel.
   */
  public BemNonLocalDataManager(BemModel model) {
    this.setModel(model);
  }

  /**
   * Initialize.
   */
  public void init() {
    // computing the nonlocal domain of each degeneration.
    ListIterator<Node> nodes1 = this.getModel().getNodesList().listIterator();
    while (nodes1.hasNext()) {
      // sbn = source bemNode.
      BemNode sbn = (BemNode) nodes1.next();
      ArrayList<Degeneration> nonLocalDomain = new ArrayList<Degeneration>();
      ListIterator<Node> nodes2 = this.getModel().getNodesList().listIterator();
      while (nodes2.hasNext()) {
        // tbn = testing bemNode.
        BemNode tbn = (BemNode) nodes2.next();
        double dist = sbn.getPoint().distance(tbn.getPoint());
        if (dist < this.getDimL()) {
          nonLocalDomain.add(tbn.getDgn());
        }     
      }
      Degeneration current = sbn.getDgn();
      current.getRepresentation().setConstitutiveVariables(Degeneration.DOMAIN, nonLocalDomain);
      current.getRepresentation().setConstitutiveVariables(Degeneration.ORIGIN,sbn.getPoint());
    }
  }

}
