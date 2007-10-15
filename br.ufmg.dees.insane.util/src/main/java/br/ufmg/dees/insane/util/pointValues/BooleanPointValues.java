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
 * Class representing BooleanPointValues
 * @author Roque Pitangueira, Samir Saliba, Flavio Fonseca, Jamile Fuina, Marcos Fonseca
 * @since August 2005, last modified October 2007
 */
public class BooleanPointValues extends PointValues  implements Serializable{
    
	private static final long serialVersionUID = 1L;
    
    private ArrayList<Boolean> booleanPointValue;
    
    /**
     * Constructs a BooleanPointValue.
     */
    public BooleanPointValues() {
        booleanPointValue = new ArrayList<Boolean>();
    }
    
    /**
     * Constructs a BooleanPointValues as a copy of the given one.
     * @param pv The BooleanPointValues to be copied.
     */
    public BooleanPointValues(BooleanPointValues pv) {
        ArrayList<Boolean> aux = new ArrayList<Boolean>();
    	for(int i=0; i<pv.getPointValue().size(); i++) {
        	aux.add(i, pv.getBooleanPointValue(i));
        }
    	booleanPointValue = aux;
    }
    
    @Override
	public ArrayList<Boolean> getPointValue(){
    	return this.booleanPointValue;
    }
    
    @Override
	public ArrayList<Double> getDoublePointValue() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public ArrayList<Integer> getIntPointValue() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
	public ArrayList<Boolean> getBooleanPointValue() {
        return this.booleanPointValue;
    }
    
    @Override
	public Boolean getPointValue(int i) {
        return this.booleanPointValue.get(i);
    }

    @Override
	public double getDoublePointValue(int i) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
	public int getIntPointValue(int i) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
	public boolean getBooleanPointValue(int i) {
        return this.booleanPointValue.get(i);
    }

    @Override
	public void setPointValueAsDouble(ArrayList<Double> dpv) {
        // TODO Auto-generated method stub
        
    }

    @Override
	public void setPointValueAsInt(ArrayList<Integer> ipv) {
        // TODO Auto-generated method stub
        
    }

    @Override
	public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {
    	for(int i=0; i<booleanPointValue.size(); i++) {
    		this.booleanPointValue.set(i, bpv.get(i));
    	}
    }

    @Override
	public void setPointValueAsDouble(int i, double d) {
        // TODO Auto-generated method stub
        
    }

    @Override
	public void setPointValueAsInt(int i, int integer) {
        // TODO Auto-generated method stub
        
    }

    @Override
	public void setPointValueAsBoolean(int i, boolean b) {
        this.booleanPointValue.set(i, b);
    }

	@Override
	public ArrayList<String> getStringPointValue() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getStringPointValue(int i) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setPointValueAsString(ArrayList<String> spv) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void setPointValueAsString(int i, String s) {
		// TODO Auto-generated method stub
		
	}
	
	@Override
	public void addPointValue(double d) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addPointValue(int integer) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void addPointValue(boolean b) {
		this.booleanPointValue.add(b);
	}

	@Override
	public void addPointValue(String s) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public int getSize() {
		return this.booleanPointValue.size();
	}
    
}