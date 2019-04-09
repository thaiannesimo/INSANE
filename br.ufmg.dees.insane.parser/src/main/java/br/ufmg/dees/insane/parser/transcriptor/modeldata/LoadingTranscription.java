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

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class that represents the loading for the model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class LoadingTranscription {

  private String id;
  private String type;
  private NodeTranscription[] nodalLoadList;
  private ArrayList<ElementLoadTranscription> elementLineLoads;

  /**
   * The constructor of this class.
   * @param id id
   * @param tipo type
   */
  public LoadingTranscription(String id, String tipo) {
    super();
    this.id = id;
    this.type = tipo;
  }

  /**
   * The constructor of this class.
   * @param id id
   */
  public LoadingTranscription(String id) {
    super();
    this.id = id;
  }

  /**
   * The constructor of this class.
   */
  public LoadingTranscription() {
    super();
  }

  /**
   * Return the String.
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the String.
   * @return the type the String.
   */
  public String getType() {
    return type;
  }

  /**
   * Set the String to type.
   * @param type the type to set
   */
  public void setType(String type) {
    this.type = type;
  }

  public NodeTranscription[] getNodalLoadList() {
    return nodalLoadList;
  }

  public void setNodalLoadList(NodeTranscription[] nodalLoadList) {
    this.nodalLoadList = nodalLoadList;
  }

  public ArrayList<ElementLoadTranscription> getElementLineLoads() {
    return elementLineLoads;
  }

  public void setElementLineLoads(ArrayList<ElementLoadTranscription> elementLineLoads) {
    this.elementLineLoads = elementLineLoads;
  }
  
}
