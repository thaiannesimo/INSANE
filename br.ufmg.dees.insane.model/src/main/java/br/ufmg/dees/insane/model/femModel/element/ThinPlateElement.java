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
package br.ufmg.dees.insane.model.femModel.element;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.KirchhoffPlate;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;

/**
 * A class representing a thin plate element. 
 * (Used in analysis with analytical integration)
 * @author Samir Silva, Roque Pitangueira
 * @since 13/09/2006
 */
public class ThinPlateElement extends Element {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a ThinPlateElement.
	 */	
	public ThinPlateElement() {
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		ListIterator<Degeneration> mps = getDegenerations().listIterator();
		while (mps.hasNext()) {
			Degeneration degeneration = mps.next();
			degeneration.update();
		}
	}

	/** {@inheritDoc} */
	@Override
	public double getElmCoefficient() {
		return 1;
	}

	/** {@inheritDoc} */
	@Override
	public void init() {
		//creating correct number of degenerations
		int[] integrationOrder = this.getShape().getDerivedIntegrationOrder();
		int dgNumber = 1;
		for (int i = 0; i < integrationOrder.length; i++) {
			dgNumber = dgNumber * integrationOrder[i];
		}
		for (int i = 1; i < dgNumber; i++) {
			this.addDegeneration(this.getDegenerations().get(0));
		}

		super.init();
	}

	/** {@inheritDoc} */
	@Override
	public void addDegeneration(Degeneration dg) {
		try {
			this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
	}

	/** {@inheritDoc} */
	@Override
	public void initDegenerations() {
		int k = 1;
		IntegrationPoint ip = new GaussPoint();
		int cont = (int) Math.sqrt(this.getDegenerations().size());
		for (int i = 0; i < cont; i++) {
			for (int j = 0; j < cont; j++) {
				Representation representation = new Representation();
				INaturalCoords nc = new INaturalCoords();
				nc.setCsi1(ip.getCoord((cont - 1), i));
				nc.setCsi2(ip.getCoord((cont - 1), j));
				representation.setNaturalcoords(nc);
				representation.setWeight(ip.getWeight((cont - 1), i) * ip.getWeight((cont - 1), j));
				representation.setAnalysisModel(this.getAnalysisModel());
				representation.setCm(this.getConstitutiveModel());
				(this.getDegenerations().get(k - 1)).setRepresentation(representation);
				(this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
				k++;
			}
		}
	}

	/**
	 * Returns this FrameElement's PrescribedDegeneration's Height.
	 * @return This FrameElement's PrescribedDegeneration's Height
	 */
	public double getThickness() {
		return (((PrescribedDegeneration) this.getDegenerations().get(0)).getThickness());
	}

	/** {@inheritDoc} */
	public double getYoungsModulus() {
		Material mat = (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial());
		return mat.getPs().getElement(0, 0);
	}

	/**
	 * 
	 * @return poisson ratio
	 */
	public double getPoissonsRatio() {
		Material mat = (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial());
		return mat.getPs().getElement(0, 1);	
	}

	/**
	 * 
	 * @return density
	 */
	public double getDensity() {
		Material mat = (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial());
		if (mat.getMaterialValues(Material.DENSITY) != null) {
			return mat.getMaterialValues(Material.DENSITY);
		} else {
			return 0.0;
		}
		
	}

	/**
	 * 
	 * @return damping
	 */
	public double getDampingFactor() {
		Material mat = (((PrescribedDegeneration) this.getDegenerations().get(0)).getMaterial());
		if (mat.getMaterialValues(Material.DAMPING_FACTOR) != null) {
			return mat.getMaterialValues(Material.DAMPING_FACTOR);
		} else {
			return 0.0;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getCartesianPointCoords(double[] point) {
		IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
		IVector pointCoords = new IVector(matrixN.getNumRow());
		pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
		return pointCoords;
	}

	/** {@inheritDoc} */
	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
		LagrangeanExtrapolation2D extra = new LagrangeanExtrapolation2D(natCoords, value);
		IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
		IVector values = new IVector(nodeNatCoords.getNumCol());
		for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
			IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
			values.setElement(i, extra.extrapolateTo(p));
		}
		return values;
	}

	/**
	 * Returns an array with this ThinPlateElement's properties.
	 * @return An array with this ThinPlateElement's properties
	 */
	public double[] getPropertiesArray() {
		double[] prop = new double[5];
		prop[0] = this.getThickness();
		prop[1] = this.getYoungsModulus();
		prop[2] = this.getPoissonsRatio();
		prop[3] = this.getDensity();
		prop[4] = this.getDampingFactor();
		return prop;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof KirchhoffPlate) {
			return true;
		}
		return false;
	} 
	
}
