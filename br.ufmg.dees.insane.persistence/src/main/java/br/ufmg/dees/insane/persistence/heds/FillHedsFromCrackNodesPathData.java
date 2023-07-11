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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * This class fill the discontinuities list.
 * @author Samuel Penna & Leandro Lopes
 * @since May 2015
 */
public class FillHedsFromCrackNodesPathData {

  /**
   * This method fill the discontinuities list.
   * @param discontinuityListElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @throws Exception e.
   */
  @SuppressWarnings("unchecked")
  public static void fillCrackNodesPathFromFile(HalfEdgeDataStructure heModel, OMElement crackNodes, String ns) throws Exception {
    // all existing discontinuities in the model.
    ArrayList<Vertex> crackNodesPath = new ArrayList<Vertex>();
    try {
      String text;

      // Read "<CrackNodes ...>"
      if (!(crackNodes == null)) {
                text = crackNodes.getText().trim();
               StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
               while(stk.hasMoreTokens()) {
                 String label = stk.nextToken().trim();
                 Vertex v = heModel.getVertex(label);
                 crackNodesPath.add(v);
               }
              }

//        } // end of while (discontinuityListIter.hasNext())
        heModel.setValue("CrackNodes", crackNodesPath);
    } catch (Exception e) {
      System.out.println("Erro fill discontinuity");
    }
  }

}
