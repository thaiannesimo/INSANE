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

import br.ufmg.dees.insane.util.geometry.IPoint3d;

import org.apache.axiom.om.OMElement;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.StringTokenizer;

import javax.xml.namespace.QName;

/**
 * A class to help handle xml file of the INSANE system.
 * 
 * @author Pitangueira, Roque Luiz
 * @since 21.05.2011
 */
public class XMLTools {

  /**
   * Gets all frame bars from a xml file.
   * 
   * @param barsNode The list of bars
   * @return All frame bars from a xml file.
   */
  @SuppressWarnings("rawtypes")
  public static ArrayList<OMElement> getAllBarsFromXML(OMElement barsNode) {
    ArrayList<OMElement> barList = new ArrayList<OMElement>();
    if (!(barsNode == null)) {
      Iterator elementListIter = barsNode.getChildElements();
      while (elementListIter.hasNext()) {
        OMElement elementNode = (OMElement) elementListIter.next();
        if (!(elementNode == null)
            && elementNode.getAttributeValue(new QName(null, "class")).trim().equals("FrameElement")) {
          barList.add(elementNode);
        }
      }
    }
    return barList;
  }

  /**
   * Get a IPoint3d from a string.
   * 
   * @param s The string
   * @return A IPoint3d from a string
   */
  public static IPoint3d getNodeCoord(String s) {
    IPoint3d coord = new IPoint3d();
    StringTokenizer stk = new StringTokenizer(s, " \t\n\r");
    coord.setX(Double.parseDouble(stk.nextToken()));
    coord.setY(Double.parseDouble(stk.nextToken()));
    if (stk.hasMoreTokens()) {
      coord.setZ(Double.parseDouble(stk.nextToken()));
    }
    return coord;
  }

  /**
   * Gets all prescribed cross section from a xml file.
   * 
   * @param sectionsNode The section list
   * @return All prescribed cross section from a xml file
   */
  @SuppressWarnings("rawtypes")
  public static ArrayList<OMElement> getAllPrescribedSectionFromXML(OMElement sectionsNode) {
    ArrayList<OMElement> sectionList = new ArrayList<OMElement>();
    if (!(sectionsNode == null)) {
      Iterator secListIter = sectionsNode.getChildElements();
      while (secListIter.hasNext()) {
        OMElement secNode = (OMElement) secListIter.next();
        if (!(secNode == null)
            && secNode.getAttributeValue(new QName(null, "class")).trim().equals("PrescribedDegeneration")) {
          sectionList.add(secNode);
        }
      }
    }
    return sectionList;
  }

  /**
   * Gets all materials from a xml file.
   * 
   * @param materialsNode The material list
   * @return All materials from a xml file.
   */
  @SuppressWarnings("rawtypes")
  public static ArrayList<OMElement> getAllElasticMaterialFromXML(OMElement materialsNode) {
    ArrayList<OMElement> materialList = new ArrayList<OMElement>();
    if (!(materialsNode == null)) {
      Iterator materialListIter = materialsNode.getChildElements();
      while (materialListIter.hasNext()) {
        OMElement matNode = (OMElement) materialListIter.next();
        if (!(matNode == null)
            && matNode.getAttributeValue(new QName(null, "class")).trim().equals("LinearElasticIsotropic")) {
          materialList.add(matNode);
        }
      }
    }
    return materialList;
  }

  /**
   * Get all valid (not null) xml element from a header.
   * 
   * @param node The header
   * @return All valid (not null) xml element from a header
   */
  @SuppressWarnings("rawtypes")
  public static ArrayList<OMElement> getAllValidChild(OMElement node) {
    ArrayList<OMElement> list = new ArrayList<OMElement>();
    if (!(node == null)) {
      Iterator iter = node.getChildElements();
      while (iter.hasNext()) {
        OMElement elm = (OMElement) iter.next();
        if (!(elm == null)) {
          list.add(elm);
        }
      }
    }
    return list;
  }
}
