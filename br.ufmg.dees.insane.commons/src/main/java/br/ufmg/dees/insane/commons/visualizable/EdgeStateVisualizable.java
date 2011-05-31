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
 * @author Samuel Penna, Roque Pitangueira & Fernandez, Luiz
 * @since October 2007
 * @version 03/10/2007 (RLF)
 */
public class EdgeStateVisualizable extends EdgeVisualizable implements Visualizable, Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * The Constructor method for this class.
	 */
	public EdgeStateVisualizable() {
		setDefault();
	}

	/** {@inheritDoc} */
	@Override
	public void setDefault() {
		this.setColor(Color.RED);
		this.setLabel("");
		this.setLabelColor(Color.RED);
		this.setLabelFontType("Arial");
		this.setLabelSize(10);
		this.setLabelStyle((byte) Font.PLAIN);
		this.setLabelOn(false);
		this.setIsOn(false);
		this.setWidth(1.0f);
		this.setSelectable(true);
		this.setInvisibleList(new ArrayList<Object>());
		this.setLabelPlace((byte) 1);
		this.setIntensity(0.5f);
		this.setBlend(false);
	}

} // end of this class
