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
package br.ufmg.dees.insane.materialMedia.materialPoint;

import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.IVector;


/** A class representing a Microplane as a Material Point.
 * @author Jamile Fuina
 * @since 24/09/2007
 */
public class MicroplaneMaterialPoint extends MaterialPoint{
	
	private static final long serialVersionUID = 1L;

	/** The components of normal vector to microplane and the weigth to numeric integration.*/
	private double n1,n2,n3, wgt;
	
	private static final double[][]  mtrx21 = new double[21][4];{
	mtrx21[0][0]  = 0.187592474085;  mtrx21[0][1]  = 0.000000000000; mtrx21[0][2] = 0.982246946377; mtrx21[0][3] = 0.0198412698413;
	mtrx21[1][0]  = 0.794654472292;  mtrx21[1][1]  =-0.525731112119; mtrx21[1][2] = 0.303530999103; mtrx21[1][3] = 0.0198412698413;
	mtrx21[2][0]  = 0.794654472292;  mtrx21[2][1]  = 0.525731112119; mtrx21[2][2] = 0.303530999103; mtrx21[2][3] = 0.0198412698413;
	mtrx21[3][0]  = 0.187592474085;  mtrx21[3][1]  =-0.850650808352; mtrx21[3][2] =-0.491123473188; mtrx21[3][3] = 0.0198412698413;
	mtrx21[4][0]  = 0.794654472292;  mtrx21[4][1]  = 0.000000000000; mtrx21[4][2] =-0.607061998207; mtrx21[4][3] = 0.0198412698413;
	mtrx21[5][0]  = 0.187592474085;  mtrx21[5][1]  = 0.850650808352; mtrx21[5][2] =-0.491123473188; mtrx21[5][3] = 0.0198412698413;
	mtrx21[6][0]  = 0.577350269190;  mtrx21[6][1]  =-0.309016994375; mtrx21[6][2] = 0.755761314076; mtrx21[6][3] = 0.0253968253968;
	mtrx21[7][0]  = 0.577350269190;  mtrx21[7][1]  = 0.309016994375; mtrx21[7][2] = 0.755761314076; mtrx21[7][3] = 0.0253968253968;
	mtrx21[8][0]  = 0.934172358963;  mtrx21[8][1]  = 0.000000000000; mtrx21[8][2] = 0.356822089773; mtrx21[8][3] = 0.0253968253968;
	mtrx21[9][0]  = 0.577350269190;  mtrx21[9][1]  =-0.809016994375; mtrx21[9][2] =-0.110264089708; mtrx21[9][3] = 0.0253968253968;
	mtrx21[10][0] = 0.934172358963;  mtrx21[10][1] =-0.309016994375; mtrx21[10][2]=-0.178411044887; mtrx21[10][3]= 0.0253968253968;
	mtrx21[11][0] = 0.934172358963;  mtrx21[11][1] = 0.309016994375; mtrx21[11][2]=-0.178411044887; mtrx21[11][3]= 0.0253968253968;
	mtrx21[12][0] = 0.577350269190;  mtrx21[12][1] = 0.809016994375; mtrx21[12][2]=-0.110264089708; mtrx21[12][3]= 0.0253968253968;
	mtrx21[13][0] = 0.577350269190;  mtrx21[13][1] =-0.500000000000; mtrx21[13][2]=-0.645497224368; mtrx21[13][3]= 0.0253968253968;
	mtrx21[14][0] = 0.577350269190;  mtrx21[14][1] = 0.500000000000; mtrx21[14][2]=-0.645497224368; mtrx21[14][3]= 0.0253968253968;
	mtrx21[15][0] = 0.356822089773;  mtrx21[15][1] =-0.809016994375; mtrx21[15][2]= 0.467086179481; mtrx21[15][3]= 0.0253968253968;
	mtrx21[16][0] = 0.356822089773;  mtrx21[16][1] = 0.000000000000; mtrx21[16][2]=-0.934172358963; mtrx21[16][3]= 0.0253968253968;
	mtrx21[17][0] = 0.356822089773;  mtrx21[17][1] = 0.809016994375; mtrx21[17][2]= 0.467086179481; mtrx21[17][3]= 0.0253968253968;
	mtrx21[18][0] = 0.000000000000;  mtrx21[18][1] =-0.500000000000; mtrx21[18][2]= 0.866025403784; mtrx21[18][3]= 0.0253968253968;
	mtrx21[19][0] = 0.000000000000;  mtrx21[19][1] =-0.500000000000; mtrx21[19][2]=-0.866025403784; mtrx21[19][3]= 0.0253968253968;
	mtrx21[20][0] = 0.000000000000;  mtrx21[20][1] = 1.000000000000; mtrx21[20][2]= 0.000000000000; mtrx21[20][3]= 0.0253968253968;}
	
	private static final double[][] mtrx33 = new double[33][4]; {
    mtrx33[0][0] = 1.000000000000;   mtrx33[0][1] = 0.000000000000;  mtrx33[0][2] = 0.000000000000;  mtrx33[0][3] = 0.0098535399343;
    mtrx33[1][0] = 0.000000000000;   mtrx33[1][1] = 1.000000000000;  mtrx33[1][2] = 0.000000000000;  mtrx33[1][3] = 0.0098535399343;
    mtrx33[2][0] = 0.000000000000;   mtrx33[2][1] = 0.000000000000;  mtrx33[2][2] = 1.000000000000;  mtrx33[2][3] = 0.0098535399343;
    mtrx33[3][0] = 0.707106781187;   mtrx33[3][1] = .707106781187;  mtrx33[3][2] = 0.000000000000;  mtrx33[3][3] = 0.0162969685886;
    mtrx33[4][0] = 0.707106781187;   mtrx33[4][1] = -0.707106781187; mtrx33[4][2] = 0.000000000000;  mtrx33[4][3] = 0.0162969685886;
    mtrx33[5][0] = 0.707106781187;   mtrx33[5][1] = 0.000000000000;  mtrx33[5][2] = 0.707106781187;  mtrx33[5][3] = 0.0162969685886;
    mtrx33[6][0] = 0.707106781187;   mtrx33[6][1] = 0.000000000000;  mtrx33[6][2] = -0.707106781187; mtrx33[6][3] = 0.0162969685886;
    mtrx33[7][0] = 0.000000000000;   mtrx33[7][1] = 0.707106781187;  mtrx33[7][2] = 0.707106781187;  mtrx33[7][3] = 0.0162969685886;
    mtrx33[8][0] = 0.000000000000;   mtrx33[8][1] = 0.707106781187;  mtrx33[8][2] = -0.707106781187; mtrx33[8][3] = 0.0162969685886;
    mtrx33[9][0] = 0.933898956394;   mtrx33[9][1] = 0.357537045978;  mtrx33[9][2] = 0.000000000000;  mtrx33[9][3] = 0.0134788844008;
    mtrx33[10][0] = 0.933898956394;  mtrx33[10][1] = -0.357537045978; mtrx33[10][2] = 0.000000000000; mtrx33[10][3] = 0.0134788844008;
    mtrx33[11][0] = 0.357537045978;  mtrx33[11][1] = 0.933898956394; mtrx33[11][2] = 0.000000000000; mtrx33[11][3] = 0.0134788844008;
    mtrx33[12][0] = 0.357537045978;  mtrx33[12][1] = -0.933898956394; mtrx33[12][2] = 0.000000000000; mtrx33[12][3] = 0.0134788844008;
    mtrx33[13][0] = 0.933898956394;  mtrx33[13][1] = 0.000000000000; mtrx33[13][2] = 0.357537045978; mtrx33[13][3] = 0.0134788844008;
    mtrx33[14][0] = 0.933898956394;  mtrx33[14][1] = 0.000000000000; mtrx33[14][2] = -0.357537045978; mtrx33[14][3] = 0.0134788844008;
    mtrx33[15][0] = 0.357537045978;  mtrx33[15][1] = 0.000000000000; mtrx33[15][2] = 0.933898956394; mtrx33[15][3] = 0.0134788844008;
    mtrx33[16][0] = 0.357537045978;  mtrx33[16][1] = 0.000000000000; mtrx33[16][2] = -0.933898956394; mtrx33[16][3] = 0.0134788844008;
    mtrx33[17][0] = 0.000000000000;  mtrx33[17][1] = 0.933898956394; mtrx33[17][2] = 0.357537045978; mtrx33[17][3] = 0.0134788844008;
    mtrx33[18][0] = 0.000000000000;  mtrx33[18][1] = 0.933898956394; mtrx33[18][2] = -0.357537045978; mtrx33[18][3] = 0.0134788844008;
    mtrx33[19][0] = 0.000000000000;  mtrx33[19][1] = 0.357537045978; mtrx33[19][2] = 0.933898956394; mtrx33[19][3] = 0.0134788844008;
    mtrx33[20][0] = 0.000000000000;  mtrx33[20][1] = 0.357537045978; mtrx33[20][2] = -0.933898956394; mtrx33[20][3] = 0.0134788844008;
    mtrx33[21][0] = 0.437263676092;  mtrx33[21][1] = 0.437263676092; mtrx33[21][2] = 0.785875915868; mtrx33[21][3] = 0.0175759912988;
    mtrx33[22][0] = 0.437263676092;  mtrx33[22][1] = 0.437263676092; mtrx33[22][2] = -0.785875915868; mtrx33[22][3] = 0.0175759912988;
    mtrx33[23][0] = 0.437263676092;  mtrx33[23][1] = -0.437263676092; mtrx33[23][2] = 0.785875915868; mtrx33[23][3] = 0.0175759912988;
    mtrx33[24][0] = 0.437263676092;  mtrx33[24][1] = -0.437263676092; mtrx33[24][2] = -0.785875915868; mtrx33[24][3] = 0.0175759912988;
    mtrx33[25][0] = 0.437263676092;  mtrx33[25][1] = 0.785875915868; mtrx33[25][2] = 0.437263676092; mtrx33[25][3] = 0.0175759912988;
    mtrx33[26][0] = 0.437263676092;  mtrx33[26][1] = 0.785875915868; mtrx33[26][2] = -0.437263676092; mtrx33[26][3] = 0.0175759912988;
    mtrx33[27][0] = 0.437263676092;  mtrx33[27][1] = -0.785875915868; mtrx33[27][2] = 0.437263676092; mtrx33[27][3] = 0.0175759912988;
    mtrx33[28][0] = 0.437263676092;  mtrx33[28][1] = -0.785875915868; mtrx33[28][2] = -0.437263676092; mtrx33[28][3] = 0.0175759912988;
    mtrx33[29][0] = 0.785875915868;  mtrx33[29][1] = 0.437263676092; mtrx33[29][2] = 0.437263676092; mtrx33[29][3] = 0.0175759912988;
    mtrx33[30][0] = 0.785875915868;  mtrx33[30][1] = 0.437263676092; mtrx33[30][2] = -0.437263676092; mtrx33[30][3] = 0.0175759912988;
    mtrx33[31][0] = 0.785875915868;  mtrx33[31][1] = -0.437263676092; mtrx33[31][2] = 0.437263676092; mtrx33[31][3] = 0.0175759912988;
    mtrx33[32][0] = 0.785875915868;  mtrx33[32][1] = -0.437263676092; mtrx33[32][2] = -0.437263676092; mtrx33[32][3] = 0.0175759912988; }
	
	/**Constructs each microplane to Microplane Constitutive Model.*/ 
	public MicroplaneMaterialPoint() {
		
	}
	/** 
 	 * Sets the components of normal vector and the weigth to numeric integration of this microplane.
 	 * @param numMaxMicroplanes The maximum number of microplanes.
 	 * @param currentMicroplane The current microplane.
 	 * @param 
 	 */ 
    public MicroplaneMaterialPoint(int numMaxMicroplanes, int currentMicroplane, Material mat, ConstitutiveModel cm, ContinuousPointModel cpm ) {
    	this.setLabel("MP-" + currentMicroplane);
    	this.setMaterial(mat);
    	this.setCm(cm);
    	this.setContinuousPointModel(cpm);	
  	  if (numMaxMicroplanes == 21) {
  		this.n1 = MicroplaneMaterialPoint.mtrx21[currentMicroplane][0];
  		this.n2 = MicroplaneMaterialPoint.mtrx21[currentMicroplane][1];
  		this.n3 = MicroplaneMaterialPoint.mtrx21[currentMicroplane][2];
  		this.wgt = MicroplaneMaterialPoint.mtrx21[currentMicroplane][3];
      }
  	if (numMaxMicroplanes == 33) {
  		this.n1 = MicroplaneMaterialPoint.mtrx33[currentMicroplane][0];
  		this.n2 = MicroplaneMaterialPoint.mtrx33[currentMicroplane][1];
  		this.n3 = MicroplaneMaterialPoint.mtrx33[currentMicroplane][2];
  		this.wgt = MicroplaneMaterialPoint.mtrx33[currentMicroplane][3];
      }
    	
    }
    
    /** {@inheritDoc} */
    public void init() {
        this.setConstitutiveVariablesMap(new HashMap<Object, Object>(this.getCm().getNumberOfVariables()));
        this.setPreviousVariablesMap(new HashMap<Object, Object>(this.getCm().getNumberOfPreviousVariables()));
        this.setConstitutiveVariables(MicroplaneConstModel.MICROPLANE, this);
        this.getCm().init(this.getPreviousVariablesMap(), this.getConstitutiveVariablesMap(), this.getContinuousPointModel(), this.getMaterial());
    }
    
    /** {@inheritDoc} */
    @Override
	public Object clone() throws CloneNotSupportedException {
    	MicroplaneMaterialPoint mp = new MicroplaneMaterialPoint();
        mp.setLabel(this.getLabel());
        mp.setMaterial(this.getMaterial());
        mp.setCm(this.getCm());
        mp.setContinuousPointModel(this.getContinuousPointModel());
        mp.n1 = this.n1;
        mp.n2 = this.n2;
        mp.n3 = this.n3;
        mp.wgt = this.wgt;
    	return mp;
    }
    
    /**
     * Returns The normal to the microplane.
     * @return The normal to the microplane
     */
    public IVector getNormal() {
    	IVector normal = new IVector(3);
		normal.setElement(0, this.n1);
		normal.setElement(1, this.n2);
		normal.setElement(2, this.n3);
		return normal;
    }
	/**
	 * @return the wgt
	 */
	public double getWgt() {
		return wgt;
	}
	/**
	 * @param wgt the wgt to set
	 */
	public void setWgt(double wgt) {
		this.wgt = wgt;
	}

}
