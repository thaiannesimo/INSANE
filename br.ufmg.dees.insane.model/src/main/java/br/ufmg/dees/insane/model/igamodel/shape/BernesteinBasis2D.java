package br.ufmg.dees.insane.model.igamodel.shape;

import br.ufmg.dees.insane.model.femmodel.shape.NcsQuadrilateral;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class BernesteinBasis2D extends NcsQuadrilateral implements IgaShape{

	//Não utilizada a classe, precisa checar
	
	
	private int poly;

	
	  public int getPoly() {
			return poly;
		}

		public void setPoly(int poly) {
			this.poly = poly;
		}
	
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		 double a = g[0];
		 double b = g[1];
		 
		 IVector n = new IVector(4);
		
		
		return null;
	}

 @Override
 public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
	    return null;
	  }
	
	
	@Override
	public IMatrix getNaturalNodalCoords() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getType() {
		return "Bernstein2D";
	}

	@Override
	public int getIntegrationOrder() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int[] getDerivedIntegrationOrder() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfNodes() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public Shape getVolumeShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getAreaShape() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Shape getLineShape() {
		// TODO Auto-generated method stub
		return null;
	}

}
