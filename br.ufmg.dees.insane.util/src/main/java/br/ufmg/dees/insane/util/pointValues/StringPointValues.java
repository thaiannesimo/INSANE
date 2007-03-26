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
package br.ufmg.dees.insane.util.pointValues;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Class representing StringPointValues
 * @author Roque, Samir, Flavio, Jamile, Marcos
 * @since Aug 2, 2005
 */
public class StringPointValues extends PointValues implements Serializable{
    
	private static final long serialVersionUID = 1L;
	
	private ArrayList<String> stringPointValue;
    
    /**Constructs a StringPointValue.*/
    public StringPointValues() {
    	stringPointValue = new ArrayList<String>();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.pointValues.PointValues#getPointValue()
     */
    public ArrayList<String> getPointValue(){
    	return this.stringPointValue;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getDoublePointValue()
     */
    public ArrayList<Double> getDoublePointValue() {
        // TODO Auto-generated method stub
        return null;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getIntPointValue()
     */
    public ArrayList<Integer> getIntPointValue() {
        // TODO Auto-generated method stub
        return null;
    }
    
	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getBooleanPointValue(int)
     */
	public ArrayList<Boolean> getBooleanPointValue() {
		// TODO Auto-generated method stub
		return null;
	}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getBooleanPointValue()
     */
    public ArrayList<String> getStringPointValue() {
        return this.stringPointValue;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.pointValues.PointValues#getPointValue(int)
     */
    public String getPointValue(int i) {
        return this.stringPointValue.get(i);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getDoublePointValue(int)
     */
    public double getDoublePointValue(int i) {
        // TODO Auto-generated method stub
        return 0;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getIntPointValue(int)
     */
    public int getIntPointValue(int i) {
        // TODO Auto-generated method stub
        return 0;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getBooleanPointValue(int)
     */
	public boolean getBooleanPointValue(int i) {
		// TODO Auto-generated method stub
		return false;
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getStringPointValue(int)
     */
    public String getStringPointValue(int i) {
        return (String)this.stringPointValue.get(i);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsDouble(double[])
     */
    public void setPointValueAsDouble(ArrayList<Double> dpv) {
        // TODO Auto-generated method stub
        
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsInt(int[])
     */
    public void setPointValueAsInt(ArrayList<Integer> ipv) {
        // TODO Auto-generated method stub
        
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsBoolean(int[])
     */
	public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {
		// TODO Auto-generated method stub
		
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsString(String[])
     */
    public void setPointValueAsString(ArrayList<String> spv) {
    	for(int i=0; i<stringPointValue.size(); i++) {
    		this.stringPointValue.set(i, (String)spv.get(i));
    	}
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsDouble(int, double)
     */
    public void setPointValueAsDouble(int i, double d) {
        // TODO Auto-generated method stub
        
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsInt(int, int)
     */
    public void setPointValueAsInt(int i, int integer) {
        // TODO Auto-generated method stub
        
    }

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsBoolean(int, String)
     */
	public void setPointValueAsBoolean(int i, boolean b) {
		// TODO Auto-generated method stub
		
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsString(int, String)
     */
    public void setPointValueAsString(int i, String s) {
        this.stringPointValue.set(i, s);
    }

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(double d)
     */
	public void addPointValue(double d) {
		Double aux = d;
		this.stringPointValue.add(aux.toString());
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(int integer)
     */
	public void addPointValue(int integer) {
		Integer aux = integer;
		this.stringPointValue.add(aux.toString());
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(boolean b)
     */
	public void addPointValue(boolean b) {
		Boolean aux = b;
		this.stringPointValue.add(aux.toString());
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(String s)
     */
	public void addPointValue(String s) {
		this.stringPointValue.add(s);
	}

	public int getSize() {
		return this.stringPointValue.size();
	}
	
	
  
}