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

import java.io.Serializable;
import java.util.Observer;

/**
 * A class to handle vtk files declared inside xml files.
 * 
 * @author Kelson Wolff
 * @since June 2017
 *
 */
public class PersistenceAsXmlAndVtk extends PersistenceAsXml implements Persistence, Observer, Serializable {
  
  private static final long serialVersionUID = 1L;

  /**
   * The default constructor of this class.
   */
  public PersistenceAsXmlAndVtk() {
    // TODO Auto-generated constructor stub
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.persistence.PersistenceAsXml#fillInsaneFromFile(java.lang.String)
   */
  @Override
  public void fillInsaneFromFile(String fileName) throws Exception {
    // TODO Auto-generated method stub
    super.fillInsaneFromFile(fileName);
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.persistence.PersistenceAsXml#fillFileFromModelOutputData()
   */
  @Override
  public void fillFileFromModelOutputData() {
    // TODO Auto-generated method stub
    super.fillFileFromModelOutputData();
  }

}
