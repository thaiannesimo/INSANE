  /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */
package br.ufmg.dees.insane.ui.rich.postp.postp_view;

import java.util.LinkedList;

import br.ufmg.dees.insane.util.IPoint3d;

public class Contour {
	
    /** List of IPoint3d of this contours */
	private LinkedList<IPoint3d> contoursVertices;
    /** Level of this contours */
    private int level;
	
	public Contour(int level){
        this.level = level;
        this.contoursVertices = new LinkedList<IPoint3d>();
	}

    public LinkedList<IPoint3d> getContoursVertices() {
        return contoursVertices;
    }

    public void setContoursVertices(LinkedList<IPoint3d> contoursVertices) {
        this.contoursVertices = contoursVertices;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

	
	
	
	
	
//**************************************************************************************************************
}//end of this class
