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

package br.ufmg.dees.insane.ui.rich.full;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.persistence.PersistenceAsXml;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.Iterator;

/**
 * @author Samuel Silva Penna
 *
 */
public class InnerSolver extends Thread {

  private PersistenceAsXml pXML;
  private FemAssembler a;
  private InternalInterface intFrame;

  /**
   * The constructor of this class.
   * 
   * @param pXML persistence
   * @param a Assembler
   * @param intFrame interface.
   */
  public InnerSolver(PersistenceAsXml pXML, FemAssembler a, InternalInterface intFrame) {
    this.pXML = pXML;
    this.a = a;
    this.intFrame = intFrame;
  }

  /**
   * (non-Javadoc).
   * 
   * @see java.lang.Thread#run()
   */
  public void run() {

    try {
      pXML.init();
      pXML.getModel().addObserver(pXML);
      Iterator<LoadCombination> it = pXML.getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        // a.assignInitialState();
        LoadCombination loadCombination = it.next();
        pXML.getSolution().setLoadCombination(loadCombination);
        PersistenceAsXml.setData(intFrame.getCombinable().getDegenerationsDataStructureMap());

        try {
          pXML.getSolution().execute();
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}