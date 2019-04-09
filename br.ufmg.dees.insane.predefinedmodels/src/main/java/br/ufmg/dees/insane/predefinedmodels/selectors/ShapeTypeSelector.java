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

package br.ufmg.dees.insane.predefinedmodels.selectors;

import br.ufmg.dees.insane.predefinedmodels.meshing.Mesh;

/** */
public class ShapeTypeSelector {

  public static final String CONSTANT = Mesh.CONSTANT;
  public static final String LINEAR = Mesh.LINEAR;
  public static final String QUADRATIC = Mesh.QUADRATIC;
  public static final String CELL_WITH_EMBEDDED_DISCONT = Mesh.CELL_WITH_EMBEDDED_DISCONT;
  public static final String NONE = Mesh.NONE;
  public static final String AS_DEFINED_BY_MODEL = Mesh.AS_DEFINED_BY_MODEL;
  
  public static final String CONSTANT2 = Mesh.CONSTANT2;
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS = Mesh.CELL_WITH_EMBEDDED_DISCONT_LINEAR_DISPLACEMENTS;
  
  public static final String LINEAR_CELL = Mesh.LINEAR_CELL;
  public static final String CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL = Mesh.CELL_WITH_EMBEDDED_DISCONT_LINEAR_CELL;
}
