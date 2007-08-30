package br.ufmg.dees.insane.model.geo.geometricTransformations;

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;

/**
 * This class is used to apply a geometric transformation over the elements.
 * @author Penna, Samuel & Pitangueira, Roque.
 * @since august 2005
 */
public class GeneralTransform extends GeoTransform implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private IMatrix matrix;
	
	public GeneralTransform(){
		
	}

	public GeneralTransform(IMatrix matrix){
		this.matrix = matrix;
	}
	
	@Override
	public IMatrix getMatrix() {
		return matrix;
	}
	
	public void setMatrix(IMatrix matrix) {
		this.matrix = matrix;
	}
	
//*****************************************************************************************
}//end of this class
