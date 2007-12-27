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

/**
 * A class representing the visualization properties.
 * @author Penna, Samuel & Pitangueira, Roque & Fernandez, Luiz
 * @since October 2007
 */
public interface Visualizable {

	/**
	 * Sets default.
	 */
    public void setDefault();

    /**
     * Returns the label.
     * @return the label
     */
    public String getLabel();

    /**
     * Sets label.
     * @param label label
     */
    public void setLabel(String label);

    /**
     * Returns label color.
     * @return label color
     */
    public Color getLabelColor();

    /**
     * Sets label color.
     * @param color label color
     */
    public void setLabelColor(Color color);

    /**
     * Returns label font type.
     * @return label font type
     */
    public String getLabelFontType();

    /**
     * Sets label font type.
     * @param font label font type
     */
    public void setLabelFontType(String font);

    /**
     * Returns label style.
     * @return label style
     */
    public byte getLabelStyle();

    /**
     * Sets label style.
     * @param style label style
     */
    public void setLabelStyle(byte style);

    /**
     * Returns label size.
     * @return label size
     */
    public int getLabelSize();

    /**
     * Sets label size.
     * @param size label size
     */
    public void setLabelSize(int size);

    /**
     * Returns if label is on.
     * @return if label is on
     */
    public boolean isLabelOn();

    /**
     * Sets if label is on.
     * @param isOn if label is on
     */
    public void setLabelOn(boolean isOn);

    /**
     * Returns color.
     * @return color
     */
    public Color getColor();

    /**
     * Sets color.
     * @param color color
     */
    public void setColor(Color color);

    /**
     * Returns if is on.
     * @return if is on
     */
    public boolean isOn();

    /**
     * Sets if is on.
     * @param isOn if is on
     */
    public void setIsOn(boolean isOn);

}
