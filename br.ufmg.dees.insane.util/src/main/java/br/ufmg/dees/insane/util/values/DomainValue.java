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

package br.ufmg.dees.insane.util.values;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a load.
 * 
 * @author Debora Cordeiro, Roque Pitangueira
 * @since 19/10/2009
 */
public class DomainValue implements Serializable {

  private static final long serialVersionUID = 1L;

  private String id;
  private ArrayList<PointValue> list;

  /**
   * Returns the list.
   * @return the list
   */
  public ArrayList<PointValue> getList() {
    return list;
  }

  /**
   * Sets the list.
   * @param list the list to set
   */
  public void setList(ArrayList<PointValue> list) {
    this.list = list;
  }

  /**
   * Returns the id.
   * @return the id
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }
}
