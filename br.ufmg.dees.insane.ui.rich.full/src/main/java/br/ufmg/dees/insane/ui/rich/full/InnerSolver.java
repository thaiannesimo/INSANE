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
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;
import br.ufmg.dees.insane.util.loads.LoadCombination;

import java.util.Iterator;

/**
 * InnerSolver class.
 * @author Samuel Silva Penna
 *
 */
public class InnerSolver extends Thread {


  private PersistenceAsXml pXML;
  private FemAssembler a;

  private PersistenceAsXml pXml;

  private InternalInterface intFrame;

  /**
   * The constructor of this class.
   * 
   * @param pXml persistence
   * @param intFrame interface.
   */
  public InnerSolver(PersistenceAsXml pXML, FemAssembler a, InternalInterface intFrame) {
    this.pXML = pXML;
    this.a = a;
    this.intFrame = intFrame;
  }

  public InnerSolver(PersistenceAsXml pXml2, InternalInterfaceAttributes intFrame2) {
    this.pXML = pXml2;
    this.intFrame = intFrame2;
  }

  @Override
  public void run() {

    try {
      pXml.init();
      pXml.getModel().addObserver(pXml);
      Iterator<LoadCombination> it = pXml.getModel().getLoadCombinationsList().iterator();
      while (it.hasNext()) {
        LoadCombination loadCombination = it.next();

        pXml.getSolution().setLoadCombination(loadCombination);
        PersistenceAsXml.setData(intFrame.getCombinable().getDegenerationsDataStructureMap());

        try {
          pXml.getSolution().execute();
        } catch (Exception e) {
          e.printStackTrace();
        }
      }

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}