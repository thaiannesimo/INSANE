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

package br.ufmg.dees.insane.model.particlemodel;

/**
 * Enum type class with the normal and intermediate ABNT sieve series.
 * 
 * @author Humberto Monteiro
 *
 */
public enum Sieves {
  
  S75MM(75.0),
  S63MM(63.0),
  S50MM(50.0),
  S37MM(37.5),
  S31MM(31.5),
  S25MM(25.0),
  S19MM(19.0),
  S12MM(12.5),
  S9MM(9.0),
  S6MM(6.3),
  S4MM(4.75),
  S2MM(2.36),
  S1MM(1.18),
  S060MM(0.60),
  S030MM(0.30),
  S015MM(0.15);
  
  private double size;
  
  private Sieves(double size) {
    this.setSize(size);    
  }

  public double getSize() {
    return size;
  }

  public void setSize(double size) {
    this.size = size;
  }

}
