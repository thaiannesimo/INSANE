package br.ufmg.dees.insane.model.igamodel.shape;

import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class BernesteinBasis1D extends NcsUnidimensional implements IgaShape {
	
	private int poly;
	
	public BernesteinBasis1D() {
		
	}
	
	public BernesteinBasis1D(int poly)
	{
		this.setPoly(poly);
	}

	@Override
	public int getPoly() {
		return poly;
	}

	@Override
	public void setPoly(int poly) {
		this.poly = poly;
		
	}
	
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		IVector Nurbs = this.getBernestein(g);
		return Nurbs;
	}
	
	 @Override
	 public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		 
		 IMatrix DerivedNurbs = this.getBernesteinDerived(g);
		 return DerivedNurbs;
	 }

	@Override
	public IMatrix getNaturalNodalCoords() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getType() {
		return "BezierBasis1D";
	}
	
	public IVector getBernestein (double[]g)
	{

		 double a = g[0];
		 
		 int poly=this.getPoly();
		 
		 IVector Bb = new IVector(poly+1);
		 
		 Bb.zero();
		 
		 Bb.setElement(0, 1);
		 
		 for (int p=1;p<=poly;p++) {
			 
			 for(int i=p+1;i>=2;i--)
			 {
				double basis=0.5*(1-a)*Bb.getElement(i-1)+0.5*(1+a)*Bb.getElement(i-2);
				Bb.setElement(i-1, basis);
			 }
			 double basis=0.5*(1-a)*Bb.getElement(0);
			 Bb.setElement(0, basis);
		 }

		return Bb;
	}

	public IMatrix getBernesteinDerived(double []g)
	{
	 double a = g[0];
		 
		 int poly=this.getPoly();
		 
		 IVector Bb = new IVector(poly+1);
		 IMatrix dB = new IMatrix(1,poly+1);
		 
		 Bb.zero();
		 dB.setZero();
		 
		 Bb.setElement(0, 1);
		 
		 for (int p=1;p<=poly;p++) {
			 
			 for(int i=p+1;i>=2;i--)
			 {
					double derivedBasis = 0.5*p*(Bb.getElement(i-2)-Bb.getElement(i-1));
					dB.setElement(0,i-1, derivedBasis);
				double basis=0.5*(1-a)*Bb.getElement(i-1)+0.5*(1+a)*Bb.getElement(i-2);
				Bb.setElement(i-1, basis);
				

			 }
			 double derivedBasis = -0.5*p*Bb.getElement(0);
			 dB.setElement(0,0,derivedBasis);
			 double basis=0.5*(1-a)*Bb.getElement(0);
			 Bb.setElement(0, basis);
			 

		 }

		return dB;
	}
	
	@Override
	public int getIntegrationOrder() {
		// TODO Auto-generated method stub
		return 2;
	}

	@Override
	public int[] getDerivedIntegrationOrder() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getNumberOfNodes() {
    int degree = this.getPoly();
    int numberOfNodes = (degree+1);
    return numberOfNodes;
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
