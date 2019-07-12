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

package br.ufmg.dees.insane.persistence.documentation;

import br.ufmg.dees.insane.materialmedia.material.Material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * A class to handle the documentation of a {@link Material} in the INSANE
 * system.
 * 
 * @author Pitangueira, Roque Luiz
 * @since 21.05.2011
 */
public class MaterialDocumentation {

  /**
   * Returns a enumeration that describes one parameter of a {@link Material},
   * given its name.
   * 
   * @param key The name of the parameter
   * @return the description of the parameter.
   */
  @SuppressWarnings("rawtypes")
  public static String getMaterialDescriptionAsText(String key) {
    ArrayList<Material> materials = Material.getDocumentables();
    Iterator matIt = (Iterator) materials.iterator();
    while (matIt.hasNext()) {
      Material mat = (Material) matIt.next();
      HashMap<String, String> materialMap = mat.getDocument();
      if (materialMap.containsKey(key)) {
        return materialMap.get(key);
      }
    }
    return "Description not found!";
  }

  /**
   * Returns a map that describes each parameter of a {@link Material}, given
   * its name.
   * 
   * @param className The name of the {@link Material} class
   * @return the description of a {@link Material} class.
   */
  @SuppressWarnings("rawtypes")
  public static HashMap<String, String> getMaterialDescriptionAsMap(String className) {
    ArrayList<Material> materials = Material.getDocumentables();
    Iterator matIt = (Iterator) materials.iterator();
    while (matIt.hasNext()) {
      Material mat = (Material) matIt.next();
      if (mat.getClass().getSimpleName().equals(className)) {
        return mat.getDocument();
      }
    }
    return null;
  }

  /**
   * Returns a enumeration that describes each parameter of a {@link Material},
   * given its name.
   * 
   * @param className The name of the {@link Material} class
   * @return the description of a {@link Material} class.
   */
  public static String getMaterialDescriptionAsEnumeration(String className) {
    String inicio = "\n";
    String enumeration = "\n";
    HashMap<String, String> map = MaterialDocumentation.getMaterialDescriptionAsMap(className);
    Set<String> set = map.keySet();
    Iterator<String> it = set.iterator();
    while (it.hasNext()) {
      String s = (String) it.next();
      if (s.equals(className)) {
        inicio = "Material " + s + ": " + map.get(s) + "\nProperties:\n";
      } else {
        enumeration += s + " = " + map.get(s) + ";\n";
      }
    }
    return inicio + enumeration;
  }
}
