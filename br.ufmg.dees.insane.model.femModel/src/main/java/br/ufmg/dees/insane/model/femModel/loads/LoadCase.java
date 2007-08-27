/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.femModel.loads;

import java.io.Serializable;

public class LoadCase  implements Serializable{
    
	private static final long serialVersionUID = 1L;
    
    private String label;
    private boolean isIncremental;
    private double factor;
    
    /**
     * @return Returns the factor.
     */
    public double getFactor() {
        return factor;
    }

    /**
     * @param factor The factor to set.
     */
    public void setFactor(double factor) {
        this.factor = factor;
    }

    /**
     * @return Returns the isIncremental.
     */
    public boolean isIncremental() {
        return isIncremental;
    }

    /**
     * @param isIncremental The isIncremental to set.
     */
    public void setIsIncremental(boolean isIncremental) {
        this.isIncremental = isIncremental;
    }

    /**
     * @return Returns the label.
     */
    public String getLabel() {
        return label;
    }

    /**
     * @param label The label to set.
     */
    public void setLabel(String label) {
        this.label = label;
    }
    
}
