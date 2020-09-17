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
 * A class representing a value on a line.
 * 
 * @author Debora Cordeiro, Roque Pitangueira
 * @since 19/10/2009, modified on july 2017 by Lapo Gori
 */
public class DomainLineValue extends DomainValue implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Default empty constructor.
   */
  public DomainLineValue() {
  }

  /**
   * Construct a domain line value and set its values list.
   * @param list the list of values
   */
  public DomainLineValue(ArrayList<PointValue> list) {
    super(list);
  }

  /**
   * Constructor a domain line value and set its label.
   * @param id the label
   */
  public DomainLineValue(String id) {
    super.setId(id);
  }

}
