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

package br.ufmg.dees.insane.persistence;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import org.apache.axiom.om.OMElement;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * This class fill the discontinuities list.
 * 
 * @author Samuel Penna & Leandro Lopes
 * @since May 2015
 */
public class FillHedsFromDiscontinuitiesData {

  /**
   * This method fill the discontinuities list.
   * 
   * @param discontinuityListElement tag.
   * @param ns namespace.
   * @param heModel data structure.
   * @throws Exception e.
   */
  @SuppressWarnings("unchecked")
  public static void fillDiscontinuitiesListFromFile(HalfEdgeDataStructure heModel, OMElement discontinuityListElement,
      String ns) throws Exception {
    // all existing discontinuities in the model.
    HashMap<String, LinkedList<Vertex>> discontinuitiesList = new HashMap<String, LinkedList<Vertex>>();
    String label = "";

    try {
      String text;

      // Read "<DiscontinuityList ...>"
      if (!(discontinuityListElement == null)) {
        Iterator<OMElement> discontinuityListIter = discontinuityListElement.getChildElements();
        while (discontinuityListIter.hasNext()) {
          LinkedList<Vertex> discontinuityPoints = new LinkedList<Vertex>();
          OMElement discontinuityNode = (OMElement) discontinuityListIter.next();

          // read each Discontinuity
          if (!(discontinuityNode == null)) {
            // Read label
            label = discontinuityNode.getAttributeValue(new QName(null, "label")).trim();

            // Read each <PathPoint>
            Iterator<OMElement> pathPointsIterator = discontinuityNode.getChildElements();

            while (pathPointsIterator.hasNext()) {
              OMElement pathPoint = pathPointsIterator.next();

              if (!(pathPoint == null) && (pathPoint.getLocalName().trim().equals("PathPoint"))) {
                text = pathPoint.getText().trim();
                IPoint3d coord = new IPoint3d();
                StringTokenizer stk = new StringTokenizer(text, " \t\n\r");
                coord.setX(Double.parseDouble(stk.nextToken()));
                coord.setY(Double.parseDouble(stk.nextToken()));
                if (stk.hasMoreTokens()) {
                  coord.setZ(Double.parseDouble(stk.nextToken()));
                }
                Vertex vertex = new Vertex("PathPoint" + "-" + (discontinuityPoints.size() + 1), coord);
                discontinuityPoints.add(vertex);
              }
            } // end of Read each "<PathPoint>"
          } // end of read each Discontinuity

          discontinuitiesList.put(label, discontinuityPoints);

        } // end of while (discontinuityListIter.hasNext())
        heModel.setValue("DiscontinuitiesList", discontinuitiesList);
      } // end of DiscontinuityListElement
    } catch (Exception e) {
      System.out.println("Erro fill discontinuity");
    }
  }

}
