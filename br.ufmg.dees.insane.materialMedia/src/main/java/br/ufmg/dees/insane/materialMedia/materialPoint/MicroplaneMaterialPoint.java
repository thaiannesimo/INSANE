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
package br.ufmg.dees.insane.materialMedia.materialPoint;

import java.util.HashMap;

import br.ufmg.dees.insane.continuousPointModel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.MicroplaneConstModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.filter.MicroplaneConstitutiveModelFilter;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** A class representing a Microplane as a Material Point.
 * @author Jamile Fuina, Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 24/09/2007
 * @version 07/09/2012, last modified September 2012
 */
public class MicroplaneMaterialPoint extends MaterialPoint {

	private static final long serialVersionUID = 1L;

	/** The components of normal vector to microplane and the weight to numeric integration.*/
	private double n1, n2, n3, wgt;
	
	public static final double[][] MTRX21SIMETRIC = {
			{ 1.000000000000, 0.000000000000, 0.000000000000, 0.0265214244093 },
			{ 0.000000000000, 1.000000000000, 0.000000000000, 0.0265214244093 },
			{ 0.000000000000, 0.000000000000, 1.000000000000, 0.0265214244093 },
			{ 0.707106781187, 0.707106781187, 0.000000000000, 0.0199301476312 },
			{ 0.707106781187, -0.707106781187, 0.000000000000, 0.0199301476312 },
			{ 0.707106781187, 0.000000000000, 0.707106781187, 0.0199301476312 },
			{ 0.707106781187, 0.000000000000, -0.707106781187, 0.0199301476312 },
			{ 0.000000000000, 0.707106781187, 0.707106781187, 0.0199301476312 },
			{ 0.000000000000, 0.707106781187, -0.707106781187, 0.0199301476312 },
			{ 0.387907304067, 0.387907304067, 0.836095596749, 0.0250712367487 },
			{ 0.387907304067, 0.387907304067, -0.836095596749, 0.0250712367487 },
			{ 0.387907304067, -0.387907304067, 0.836095596749, 0.0250712367487 },
			{ 0.387907304067, -0.387907304067, -0.836095596749, 0.0250712367487 },
			{ 0.387907304067, 0.836095596749, 0.387907304067, 0.0250712367487 },
			{ 0.387907304067, 0.836095596749, -0.387907304067, 0.0250712367487 },
			{ 0.387907304067, -0.836095596749, 0.387907304067, 0.0250712367487 },
			{ 0.387907304067, -0.836095596749, -0.387907304067, 0.0250712367487 },
			{ 0.836095596749, 0.387907304067, 0.387907304067, 0.0250712367487 },
			{ 0.836095596749, 0.387907304067, -0.387907304067, 0.0250712367487 },
			{ 0.836095596749, -0.387907304067, 0.387907304067, 0.0250712367487 },
			{ 0.836095596749, -0.387907304067, -0.387907304067, 0.0250712367487 }, };
	
		private static final double[][] MTRX21NONSIMETRIC = new double[21][4]; {
			MTRX21NONSIMETRIC[0][0]  = 0.187592474085; MTRX21NONSIMETRIC[0][1]  = 0.000000000000;  MTRX21NONSIMETRIC[0][2] = 0.982246946377;   MTRX21NONSIMETRIC[0][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[1][0]  = 0.794654472292; MTRX21NONSIMETRIC[1][1]  = -0.525731112119; MTRX21NONSIMETRIC[1][2] = 0.303530999103;   MTRX21NONSIMETRIC[1][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[2][0]  = 0.794654472292; MTRX21NONSIMETRIC[2][1]  = 0.525731112119;  MTRX21NONSIMETRIC[2][2] = 0.303530999103;   MTRX21NONSIMETRIC[2][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[3][0]  = 0.187592474085; MTRX21NONSIMETRIC[3][1]  = -0.850650808352; MTRX21NONSIMETRIC[3][2] = -0.491123473188;  MTRX21NONSIMETRIC[3][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[4][0]  = 0.794654472292; MTRX21NONSIMETRIC[4][1]  = 0.000000000000;  MTRX21NONSIMETRIC[4][2] = -0.607061998207;  MTRX21NONSIMETRIC[4][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[5][0]  = 0.187592474085; MTRX21NONSIMETRIC[5][1]  = 0.850650808352;  MTRX21NONSIMETRIC[5][2] = -0.491123473188;  MTRX21NONSIMETRIC[5][3] = 0.0198412698413;
			MTRX21NONSIMETRIC[6][0]  = 0.577350269190; MTRX21NONSIMETRIC[6][1]  = -0.309016994375; MTRX21NONSIMETRIC[6][2] = 0.755761314076;   MTRX21NONSIMETRIC[6][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[7][0]  = 0.577350269190; MTRX21NONSIMETRIC[7][1]  = 0.309016994375;  MTRX21NONSIMETRIC[7][2] = 0.755761314076;   MTRX21NONSIMETRIC[7][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[8][0]  = 0.934172358963; MTRX21NONSIMETRIC[8][1]  = 0.000000000000;  MTRX21NONSIMETRIC[8][2] = 0.356822089773;   MTRX21NONSIMETRIC[8][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[9][0]  = 0.577350269190; MTRX21NONSIMETRIC[9][1]  = -0.809016994375; MTRX21NONSIMETRIC[9][2] = -0.110264089708;  MTRX21NONSIMETRIC[9][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[10][0] = 0.934172358963; MTRX21NONSIMETRIC[10][1] = -0.309016994375; MTRX21NONSIMETRIC[10][2] = -0.178411044887; MTRX21NONSIMETRIC[10][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[11][0] = 0.934172358963; MTRX21NONSIMETRIC[11][1] = 0.309016994375;  MTRX21NONSIMETRIC[11][2] = -0.178411044887; MTRX21NONSIMETRIC[11][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[12][0] = 0.577350269190; MTRX21NONSIMETRIC[12][1] = 0.809016994375;  MTRX21NONSIMETRIC[12][2] = -0.110264089708; MTRX21NONSIMETRIC[12][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[13][0] = 0.577350269190; MTRX21NONSIMETRIC[13][1] = -0.500000000000; MTRX21NONSIMETRIC[13][2] = -0.645497224368; MTRX21NONSIMETRIC[13][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[14][0] = 0.577350269190; MTRX21NONSIMETRIC[14][1] = 0.500000000000;  MTRX21NONSIMETRIC[14][2] = -0.645497224368; MTRX21NONSIMETRIC[14][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[15][0] = 0.356822089773; MTRX21NONSIMETRIC[15][1] = -0.809016994375; MTRX21NONSIMETRIC[15][2] = 0.467086179481;  MTRX21NONSIMETRIC[15][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[16][0] = 0.356822089773; MTRX21NONSIMETRIC[16][1] = 0.000000000000;  MTRX21NONSIMETRIC[16][2] = -0.934172358963; MTRX21NONSIMETRIC[16][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[17][0] = 0.356822089773; MTRX21NONSIMETRIC[17][1] = 0.809016994375;  MTRX21NONSIMETRIC[17][2] = 0.467086179481;  MTRX21NONSIMETRIC[17][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[18][0] = 0.000000000000; MTRX21NONSIMETRIC[18][1] = -0.500000000000; MTRX21NONSIMETRIC[18][2] = 0.866025403784;  MTRX21NONSIMETRIC[18][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[19][0] = 0.000000000000; MTRX21NONSIMETRIC[19][1] = -0.500000000000; MTRX21NONSIMETRIC[19][2] = -0.866025403784; MTRX21NONSIMETRIC[19][3] = 0.0253968253968;
			MTRX21NONSIMETRIC[20][0] = 0.000000000000; MTRX21NONSIMETRIC[20][1] = 1.000000000000;  MTRX21NONSIMETRIC[20][2] = 0.000000000000;  MTRX21NONSIMETRIC[20][3] = 0.0253968253968; }

		private static final double[][] MTRX33 = new double[33][4]; {
			MTRX33[0][0] = 1.000000000000;  MTRX33[0][1] = 0.000000000000;   MTRX33[0][2] = 0.000000000000;   MTRX33[0][3] = 0.0098535399343;
			MTRX33[1][0] = 0.000000000000;  MTRX33[1][1] = 1.000000000000;   MTRX33[1][2] = 0.000000000000;   MTRX33[1][3] = 0.0098535399343;
			MTRX33[2][0] = 0.000000000000;  MTRX33[2][1] = 0.000000000000;   MTRX33[2][2] = 1.000000000000;   MTRX33[2][3] = 0.0098535399343;
			MTRX33[3][0] = 0.707106781187;  MTRX33[3][1] = 0.707106781187;    MTRX33[3][2] = 0.000000000000;   MTRX33[3][3] = 0.0162969685886;
			MTRX33[4][0] = 0.707106781187;  MTRX33[4][1] = -0.707106781187;  MTRX33[4][2] = 0.000000000000;   MTRX33[4][3] = 0.0162969685886;
			MTRX33[5][0] = 0.707106781187;  MTRX33[5][1] = 0.000000000000;   MTRX33[5][2] = 0.707106781187;   MTRX33[5][3] = 0.0162969685886;
			MTRX33[6][0] = 0.707106781187;  MTRX33[6][1] = 0.000000000000;   MTRX33[6][2] = -0.707106781187;  MTRX33[6][3] = 0.0162969685886;
			MTRX33[7][0] = 0.000000000000;  MTRX33[7][1] = 0.707106781187;   MTRX33[7][2] = 0.707106781187;   MTRX33[7][3] = 0.0162969685886;
			MTRX33[8][0] = 0.000000000000;  MTRX33[8][1] = 0.707106781187;   MTRX33[8][2] = -0.707106781187;  MTRX33[8][3] = 0.0162969685886;
			MTRX33[9][0] = 0.933898956394;  MTRX33[9][1] = 0.357537045978;   MTRX33[9][2] = 0.000000000000;   MTRX33[9][3] = 0.0134788844008;
			MTRX33[10][0] = 0.933898956394; MTRX33[10][1] = -0.357537045978; MTRX33[10][2] = 0.000000000000;  MTRX33[10][3] = 0.0134788844008;
			MTRX33[11][0] = 0.357537045978; MTRX33[11][1] = 0.933898956394;  MTRX33[11][2] = 0.000000000000;  MTRX33[11][3] = 0.0134788844008;
			MTRX33[12][0] = 0.357537045978; MTRX33[12][1] = -0.933898956394; MTRX33[12][2] = 0.000000000000;  MTRX33[12][3] = 0.0134788844008;
			MTRX33[13][0] = 0.933898956394; MTRX33[13][1] = 0.000000000000;  MTRX33[13][2] = 0.357537045978;  MTRX33[13][3] = 0.0134788844008;
			MTRX33[14][0] = 0.933898956394; MTRX33[14][1] = 0.000000000000;  MTRX33[14][2] = -0.357537045978; MTRX33[14][3] = 0.0134788844008;
			MTRX33[15][0] = 0.357537045978; MTRX33[15][1] = 0.000000000000;  MTRX33[15][2] = 0.933898956394;  MTRX33[15][3] = 0.0134788844008;
			MTRX33[16][0] = 0.357537045978; MTRX33[16][1] = 0.000000000000;  MTRX33[16][2] = -0.933898956394; MTRX33[16][3] = 0.0134788844008;
			MTRX33[17][0] = 0.000000000000; MTRX33[17][1] = 0.933898956394;  MTRX33[17][2] = 0.357537045978;  MTRX33[17][3] = 0.0134788844008;
			MTRX33[18][0] = 0.000000000000; MTRX33[18][1] = 0.933898956394;  MTRX33[18][2] = -0.357537045978; MTRX33[18][3] = 0.0134788844008;
			MTRX33[19][0] = 0.000000000000; MTRX33[19][1] = 0.357537045978;  MTRX33[19][2] = 0.933898956394;  MTRX33[19][3] = 0.0134788844008;
			MTRX33[20][0] = 0.000000000000; MTRX33[20][1] = 0.357537045978;  MTRX33[20][2] = -0.933898956394; MTRX33[20][3] = 0.0134788844008;
			MTRX33[21][0] = 0.437263676092; MTRX33[21][1] = 0.437263676092;  MTRX33[21][2] = 0.785875915868;  MTRX33[21][3] = 0.0175759912988;
			MTRX33[22][0] = 0.437263676092; MTRX33[22][1] = 0.437263676092;  MTRX33[22][2] = -0.785875915868; MTRX33[22][3] = 0.0175759912988;
			MTRX33[23][0] = 0.437263676092; MTRX33[23][1] = -0.437263676092; MTRX33[23][2] = 0.785875915868;  MTRX33[23][3] = 0.0175759912988;
			MTRX33[24][0] = 0.437263676092; MTRX33[24][1] = -0.437263676092; MTRX33[24][2] = -0.785875915868; MTRX33[24][3] = 0.0175759912988;
			MTRX33[25][0] = 0.437263676092; MTRX33[25][1] = 0.785875915868;  MTRX33[25][2] = 0.437263676092;  MTRX33[25][3] = 0.0175759912988;
			MTRX33[26][0] = 0.437263676092; MTRX33[26][1] = 0.785875915868;  MTRX33[26][2] = -0.437263676092; MTRX33[26][3] = 0.0175759912988;
			MTRX33[27][0] = 0.437263676092; MTRX33[27][1] = -0.785875915868; MTRX33[27][2] = 0.437263676092;  MTRX33[27][3] = 0.0175759912988;
			MTRX33[28][0] = 0.437263676092; MTRX33[28][1] = -0.785875915868; MTRX33[28][2] = -0.437263676092; MTRX33[28][3] = 0.0175759912988;
			MTRX33[29][0] = 0.785875915868; MTRX33[29][1] = 0.437263676092;  MTRX33[29][2] = 0.437263676092;  MTRX33[29][3] = 0.0175759912988;
			MTRX33[30][0] = 0.785875915868; MTRX33[30][1] = 0.437263676092;  MTRX33[30][2] = -0.437263676092; MTRX33[30][3] = 0.0175759912988;
			MTRX33[31][0] = 0.785875915868; MTRX33[31][1] = -0.437263676092; MTRX33[31][2] = 0.437263676092;  MTRX33[31][3] = 0.0175759912988;
			MTRX33[32][0] = 0.785875915868; MTRX33[32][1] = -0.437263676092; MTRX33[32][2] = -0.437263676092; MTRX33[32][3] = 0.0175759912988; }

	/**Constructs each microplane to Microplane Constitutive Model.*/
	public MicroplaneMaterialPoint() {
	}

	/** 
	 * Sets the components of normal vector and the weigth to numeric integration of this microplane.
	 * @param numMaxMicroplanes The maximum number of microplanes.
	 * @param currentMicroplane The current microplane.
	 * @param mat The material
	 * @param sym It says if the table of microplanes is symmetrical or not.
	 * @param cm The constitutive model
	 * @param cpm The continuous point model
	 */
	public MicroplaneMaterialPoint(int numMaxMicroplanes, boolean sym, int currentMicroplane, Material mat, ConstitutiveModel cm,
			ContinuousPointModel cpm) {
		this.setLabel("MP-" + currentMicroplane);
		this.setMaterial(mat);
		this.setCm(cm);
		this.setContinuousPointModel(cpm);
		if (numMaxMicroplanes == 21 && !sym) {
			this.n1 = MTRX21NONSIMETRIC[currentMicroplane][0];
			this.n2 = MTRX21NONSIMETRIC[currentMicroplane][1];
			this.n3 = MTRX21NONSIMETRIC[currentMicroplane][2];
			this.wgt = MTRX21NONSIMETRIC[currentMicroplane][3];
		}
		if (numMaxMicroplanes == 21 && sym) {
			this.n1 = MTRX21SIMETRIC[currentMicroplane][0];
			this.n2 = MTRX21SIMETRIC[currentMicroplane][1];
			this.n3 = MTRX21SIMETRIC[currentMicroplane][2];
			this.wgt = MTRX21SIMETRIC[currentMicroplane][3];
		}
		if (numMaxMicroplanes == 33) {
			this.n1 = MTRX33[currentMicroplane][0];
			this.n2 = MTRX33[currentMicroplane][1];
			this.n3 = MTRX33[currentMicroplane][2];
			this.wgt = MTRX33[currentMicroplane][3];
		}
	}
	
	/** 
	 * Sets the components of normal vector and the weigth to numeric integration of this microplane.
	 * @param numMaxMicroplanes The maximum number of microplanes.
	 * @param currentMicroplane The current microplane.
	 * @param mat The material
	 * @param sym It says if the table of microplanes is symmetrical or not.
	 * @param cmf The Unified Constitutive Model
	 * @param cpm The continuous point model
	 */
	public MicroplaneMaterialPoint(int numMaxMicroplanes, boolean sym, int currentMicroplane, Material mat, MicroplaneConstitutiveModelFilter cmf,
			ContinuousPointModel cpm) {
		this.setLabel("MP-" + currentMicroplane);
		this.setMaterial(mat);
		this.setCmf(cmf);
		this.setContinuousPointModel(cpm);
		if (numMaxMicroplanes == 21 && !sym) {
			this.n1 = MTRX21NONSIMETRIC[currentMicroplane][0];
			this.n2 = MTRX21NONSIMETRIC[currentMicroplane][1];
			this.n3 = MTRX21NONSIMETRIC[currentMicroplane][2];
			this.wgt = MTRX21NONSIMETRIC[currentMicroplane][3];
		}
		if (numMaxMicroplanes == 21 && sym) {
			this.n1 = MTRX21SIMETRIC[currentMicroplane][0];
			this.n2 = MTRX21SIMETRIC[currentMicroplane][1];
			this.n3 = MTRX21SIMETRIC[currentMicroplane][2];
			this.wgt = MTRX21SIMETRIC[currentMicroplane][3];
		}
		if (numMaxMicroplanes == 33) {
			this.n1 = MTRX33[currentMicroplane][0];
			this.n2 = MTRX33[currentMicroplane][1];
			this.n3 = MTRX33[currentMicroplane][2];
			this.wgt = MTRX33[currentMicroplane][3];
		}
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		this.setConstitutiveVariablesMap(new HashMap<Object, Object>(this.getCm().getNumberOfVariables()));
		this.setPreviousVariablesMap(new HashMap<Object, Object>(this.getCm().getNumberOfPreviousVariables()));
		this.setConstitutiveVariables(MicroplaneConstModel.MICROPLANE, this); // Está especializada para MicroplaneConstModel!!! Ver????
		this.setConstitutiveVariables(MicroplaneConstitutiveModelFilter.MICROPLANE, this); // ?????
		this.getCm().init(this.getPreviousVariablesMap(), this.getConstitutiveVariablesMap(), this.getContinuousPointModel(), this.getMaterial());
	}

	/** {@inheritDoc} */
	@Override
	public Object clone() throws CloneNotSupportedException {
		MicroplaneMaterialPoint mp = new MicroplaneMaterialPoint();
		mp.setLabel(this.getLabel());
		mp.setMaterial(this.getMaterial());
		mp.setCm(this.getCm());
		mp.setCmf(this.getCmf()); // ?????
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
	 * Returns the weight for numeric integration this microplane.
	 * @return the wgt
	 */
	public double getWgt() {
		return wgt;
	}
	/**
	 * Sets the weight for numeric integration this microplane.
	 * @param wgt the wgt to set
	 */
	public void setWgt(double wgt) {
		this.wgt = wgt;
	}
}