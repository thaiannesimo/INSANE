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

package br.ufmg.dees.insane.model.geo.geometricTransformations.transformations;

import br.ufmg.dees.insane.util.IMatrix;

/**
 * @author Ferraz, Rafaela & Penna, Samuel
 * @version 1.0
 */
public class ScaleTransform extends Transformation{
	
    private double Sx;
    private double Sy;
    private double Sz;
   
    public ScaleTransform(double Sx, double Sy, double Sz){
        this.Sx = Sx;
        this.Sy = Sy;
        this.Sz = Sz;
    }

    public double getSx(){
        return Sx;      
    }
    
    public double getSy(){
        return Sy;      
    }
    
    public double getSz(){
        return Sz;      
    }
    
    public void setSx(double Sx){
        this.Sx = Sx;       
    }
    
    public void setSy(double Sy){
        this.Sy = Sy;       
    }
    
    public void setSz(double Sz){
        this.Sz = Sz;       
    }

    @Override
	public IMatrix getMatrix(){
        IMatrix p = new IMatrix (4,4);
        p.setElement(0,0,Sx);
        p.setElement(1,1,Sy);
        p.setElement(2,2,Sz);
        p.setElement(3,3,1);
        return p;
    }
//****************************************************************************
}//end of this class
