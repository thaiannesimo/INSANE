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
 * Class representing DoublePointValues
 * @author Roque, Marcos, Samir, Flavio, Jamile
 * @since Aug 2, 2005
 */
public class IntPointValues extends PointValues implements Serializable{
    
	private static final long serialVersionUID = 1L;
    
    private ArrayList<Integer> intPointValue;
    
    /**Constructs a IntPointValues and sets its size to 6.*/
    public IntPointValues() {
        intPointValue = new ArrayList<Integer>();
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.pointValues.PointValues#getPointValue()
     */
    @Override
	public ArrayList<Integer> getPointValue(){
    	return this.intPointValue;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getDoublePointValue()
     */
    @Override
	public ArrayList<Double> getDoublePointValue() {
        ArrayList<Double> aux = new ArrayList<Double>();
        for(int i=0; i<intPointValue.size(); i++) {
        	aux.set(i, this.getDoublePointValue(i));
        }
        return aux;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getIntPointValue()
     */
    @Override
	public ArrayList<Integer> getIntPointValue() {
        return this.intPointValue;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getBooleanPointValue()
     */
    @Override
	public ArrayList<Boolean> getBooleanPointValue() {
        // TODO Auto-generated method stub
        return null;
    }
    
    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.pointValues.PointValues#getPointValue(int)
     */
    @Override
	public Integer getPointValue(int i) {
        return this.intPointValue.get(i);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getintPointValue(int)
     */
    @Override
	public double getDoublePointValue(int i) {
        return this.intPointValue.get(i);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getIntPointValue(int)
     */
    @Override
	public int getIntPointValue(int i) {
        return intPointValue.get(i);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#getBooleanPointValue(int)
     */
    @Override
	public boolean getBooleanPointValue(int i) {
        return false;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsDouble(double[])
     */
    @Override
	public void setPointValueAsDouble(ArrayList<Double> dpv) {
        ArrayList<Integer> aux = new ArrayList<Integer>();
        for(int i=0; i<intPointValue.size(); i++) {
        	aux.set(i, dpv.get(i).intValue());
    	}
    	this.intPointValue=aux;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsInt(int[])
     */
    @Override
	public void setPointValueAsInt(ArrayList<Integer> ipv) {
        this.intPointValue = ipv;
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsBoolean(boolean[])
     */
    @Override
	public void setPointValueAsBoolean(ArrayList<Boolean> bpv) {}

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsDouble(int, double)
     */
    @Override
	public void setPointValueAsDouble(int i, double d) {
        this.intPointValue.set(i, (int)d);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsInt(int, int)
     */
    @Override
	public void setPointValueAsInt(int i, int integer) {
        this.intPointValue.set(i, integer);
    }

    /* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#setPointValueAsBoolean(int, boolean)
     */
    @Override
	public void setPointValueAsBoolean(int i, boolean b) {}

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

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(double d)
     */
	@Override
	public void addPointValue(double d) {
		this.intPointValue.add((int)d);
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(int integer)
     */
	@Override
	public void addPointValue(int integer) {
		this.intPointValue.add(integer);
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(boolean b)
     */
	@Override
	public void addPointValue(boolean b) {
		// TODO Auto-generated method stub
	}

	/* (non-Javadoc)
     * @see br.ufmg.dees.insane.util.PointValues#addPointValue(String s)
     */
	@Override
	public void addPointValue(String s) {
		Integer aux = Integer.parseInt(s);
		this.intPointValue.add(aux);
	}

	@Override
	public int getSize() {
		return this.intPointValue.size();
	}
  


}