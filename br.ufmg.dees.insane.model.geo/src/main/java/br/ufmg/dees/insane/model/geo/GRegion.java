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
package br.ufmg.dees.insane.model.geo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GRegion implements Serializable {
	
	private static final long serialVersionUID = 1L;
    private int label = 0;
	private List<GCurve> curves = new ArrayList<GCurve>();
	private ArrayList<Object> elements = new ArrayList<Object>();
	private GPoint firstPoint;
	
//*****************************************************************************
	
	public GRegion() {
		this(0);
	}
	
//*****************************************************************************
	
	public GRegion(int x) {
		this.label = x;
	}
	
//*****************************************************************************
	
	@SuppressWarnings("unchecked")
	public GRegion(int x, ArrayList<GCurve> y) {
		this.label = x;
		this.curves = (ArrayList<GCurve>)y.clone();
		this.firstPoint = (GPoint)( curves.get(0).getFirstPoint() );
	}
	
//*****************************************************************************
	
	public void setLabel(int lb) {
		this.label = lb;
	}
	
//*****************************************************************************
	
    public int getLabel( ) {
        return label;
    }
	
//*****************************************************************************
	
	public GPoint getFirstPoint( ) {
		return firstPoint;
	}
	
//*****************************************************************************
	
    public List<GCurve> getCurves( ) {
        return curves;
    }
	
//*****************************************************************************
	
    public ArrayList<Object> getElements( ) {
        return elements;
    }
    
//*****************************************************************************
	
    public void setElements(ArrayList<Object> els) {
        this.elements = els;
    }
	
//*****************************************************************************
	
	public void clearElements( ) {
		elements.clear();
	}
	
//*****************************************************************************
}

