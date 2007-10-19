/*
 *  INSANE - Interactive Structural Analysis Environment
 *
 *  Copyright (C) 2003-2007
 *  Universidade Federal de Minas Gerais
 *  Escola de Engenharia
 *  Departamento de Engenharia de Estruturas
 *
 *  Author's email :    insane@dees.ufmg.br
 *  Author's website :  http://www.dees.ufmg.br/insane
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.parser.parserValues;

import java.util.ArrayList;

import br.ufmg.dees.insane.util.IPoint3d;

public class Value{

    private String label;
    private ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    private ArrayList<Double> values = new ArrayList<Double>();

    public Value(String label, ArrayList<IPoint3d> points,ArrayList<Double> values) {
	this.label = label;
	this.points = points;
	this.values = values;
    }

    public Value(){
    }

    /**
     * @return the label
     */
    public String getLabel() {
	return label;
    }

    /**
     * @param label the label to set
     */
    public void setLabel(String label) {
	this.label = label;
    }

    /**
     * @return the points
     */
    public ArrayList<IPoint3d> getPoints() {
	return points;
    }

    /**
     * @param points the points to set
     */
    public void setPoints(ArrayList<IPoint3d> points) {
	this.points = points;
    }

    /**
     * @return the values
     */
    public ArrayList<Double> getValues() {
	return values;
    }

    /**
     * @param values the values to set
     */
    public void setValues(ArrayList<Double> values) {
	this.values = values;
    }



}//end of this class
