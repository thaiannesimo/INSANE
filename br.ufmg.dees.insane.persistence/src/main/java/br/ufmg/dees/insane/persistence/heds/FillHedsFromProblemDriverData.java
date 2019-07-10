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

package br.ufmg.dees.insane.persistence.heds;

import org.apache.axiom.om.OMElement;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;

/**
 * FillHedsFromProblemDriverData class.
 * @author Samuel Silva Penna
 */
public class FillHedsFromProblemDriverData {

  /**
   * fillProblemDriverFromFile.
   * @param xmlElement xmlElement
   * @param ns namespace
   * @param heModel data structure.
   * @throws Exception Exception The exception.
   */
  public static void fillProblemDriverFromFile(HalfEdgeDataStructure heModel, OMElement xmlElement, String ns) throws Exception {
    try {
      String text;
      if (!(xmlElement == null)) {
        text = xmlElement.getText().trim();
        ProblemDriver probDriver = ProblemDriver.createInstance(text);
        heModel.setValue("ProblemDriver", probDriver.getLabel());
      } // end of if (!(xmlElement==null))
    } catch (Exception e) {
      System.out.println("Error fill Problem Driver!");
      System.out.println(e.getLocalizedMessage());
      throw new Exception("Error at the xml file.\n" + e.getLocalizedMessage());
    }
  }

}
