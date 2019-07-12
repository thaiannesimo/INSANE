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

import com.bea.xml.stream.util.ArrayIterator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * A class to handle the documentation of INSANE system.
 * 
 * @author Pitangueira, Roque Luiz
 * @since 21.05.2011
 */
public class InsaneDocumentation {
  public static final String INSANE = "A open source software for structural analysis.";

  private static HashMap<String, String> insaneDescription = null;

  /**
   * Returns the INSANE description of the given key.
   * 
   * @param key The key to be described.
   * @return The description of the key
   */
  public static String getInsaneDescription(String key) {
    initInsaneKeys();
    if (InsaneDocumentation.insaneDescription.containsKey(key)) {
      return InsaneDocumentation.insaneDescription.get(key);
    } else {
      return "Description not found!";
    }
  }

  /**
   * Initializes the keys of INSANE system.
   */
  private static void initInsaneKeys() {
    InsaneDocumentation.insaneDescription = new HashMap<String, String>();
    InsaneDocumentation.insaneDescription.put(InsaneDocumentation.INSANE, INSANE);

    // Material keys
    ArrayList<Material> materials = Material.getDocumentables();
    ArrayIterator matIt = (ArrayIterator) materials.iterator();
    while (matIt.hasNext()) {
      Material mat = (Material) matIt.next();
      HashMap<String, String> materialMap = mat.getDocument();
      Set<String> matKeys = materialMap.keySet();
      Iterator<String> it = matKeys.iterator();
      while (it.hasNext()) {
        String s = (String) it.next();
        InsaneDocumentation.insaneDescription.put(s, materialMap.get(s));
      }
    }
  }
}
