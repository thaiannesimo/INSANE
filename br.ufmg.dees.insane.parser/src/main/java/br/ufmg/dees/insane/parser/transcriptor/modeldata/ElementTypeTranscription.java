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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

/**
 * A class that represents the type of model element ANSYS.
 * 
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class ElementTypeTranscription {

  private String id;
  private String typeET;

  /**
   * The constructor of this class.
   * 
   * @param id id
   * @param tipo type
   */
  public ElementTypeTranscription(String id, String tipo) {
    super();
    this.id = id;
    this.typeET = tipo;
  }

  /**
   * Return the String.
   * 
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * 
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the String.
   * 
   * @return the typeET the String.
   */
  public String getTypeET() {
    return typeET;
  }

  /**
   * Set the String to typeET.
   * 
   * @param typeET the typeET to set
   */
  public void setTypeET(String typeET) {
    this.typeET = typeET;
  }

}
