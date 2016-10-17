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

package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class FaceStateVisualizable extends FaceVisualizable implements Visualizable, Serializable {

  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  /**
   * The Constructor method for this class.
   */
  public FaceStateVisualizable() {
    setDefault();
  }

  /** {@inheritDoc} */
  public void setDefault() {
    this.setColor(new Color(0, 51, 102));
    this.setLabel("");
    this.setLabelColor(Color.RED);
    this.setLabelFontType("Arial");
    this.setLabelSize(10);
    this.setLabelStyle((byte) Font.PLAIN);
    this.setLabelOn(false);
    this.setIsOn(false);
    this.setFillType("TRANSPARENT");
    this.setIntensity(0.75f);
    this.setBlend(false);
    this.setSelectable(true);
    this.setInvisibleList(new ArrayList<Object>());
  }

} // End Of This Class
