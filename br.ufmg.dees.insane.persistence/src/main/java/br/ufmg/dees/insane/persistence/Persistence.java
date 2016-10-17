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

/**
 * An interface containing the Model and the main class of the PersistFromXMLOLD
 * application.
 * 
 * @author Roque, CENOURA!!!
 * @since Aug 2, 2005
 * 
 *        Added throws Exception at the fillInsaneFromFile and fillFileFromModel
 *        by Luciana - 26/05/07
 */
public interface Persistence {

  /**
   * Builds the Solution and Model from the data in a file.
   * 
   * @param file The name of the input file.
   * @throws Exception An Exception can be thrown
   */
  public abstract void fillInsaneFromFile(String file) throws Exception;

  /**
   * Builds the File from the Model.
   * 
   * @throws Exception An Exception can be thrown
   */
  public abstract void fillFileFromModelOutputData() throws Exception;

}
