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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Solid;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;

import java.util.LinkedList;

import javax.xml.namespace.QName;

import org.apache.axiom.om.OMElement;

/**
 * FillHedsFromModelData class.
 * @author Samuel Silva Penna
 */
public class FillHedsFromModelData {

  /**
   * fillModelFromFile.
   * @param root omelement
   * @param ns namespace
   * @param heModel data structure.
   * @throws Exception Exception The exception.
   */
  public static void fillModelFromFile(HalfEdgeDataStructure heModel, OMElement root, String ns) throws Exception {
    // All the classes which will be instantiated are declared here
    LinkedList<Solid> solids = new LinkedList<Solid>();
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    LinkedList<Edge> edges = new LinkedList<Edge>();
    LinkedList<Face> faces = new LinkedList<Face>();
    try {
      // Read "<Model ...>"
      OMElement modelElement = root.getFirstChildWithName(new QName(ns, "Model"));
      if (!(modelElement == null)) {
        String text = modelElement.getAttributeValue(new QName(null, "class")).trim();
        heModel.setId(text);
      }
      heModel.setSolidsList(solids);
      heModel.setVerticesList(vertices);
      heModel.setEdgesList(edges);
      heModel.setFacesList(faces);
    } catch (Exception e) {
      System.out.println("Error fill model");
    }
  }

}
