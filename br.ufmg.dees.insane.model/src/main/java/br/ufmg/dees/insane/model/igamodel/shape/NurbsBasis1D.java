package br.ufmg.dees.insane.model.igamodel.shape;

import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

//Não utilizada, precisa checar

public class NurbsBasis1D extends NcsUnidimensional implements IgaShape{
	
	private int poly;

	
	  public int getPoly() {
			return poly;
		}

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
	
	//Provisorio
   IMatrix natCoords = new IMatrix(2, 4);

   // coordenadas naturais de xi
   natCoords.setElement(0, 0, -1);
   natCoords.setElement(0, 1, 1);
   natCoords.setElement(0, 2, 1);
   natCoords.setElement(0, 3, -1);

   // coordenadas naturais de eta
   natCoords.setElement(1, 0, -1);
   natCoords.setElement(1, 1, -1);
   natCoords.setElement(1, 2, 1);
   natCoords.setElement(1, 3, 1);

   return natCoords;
 }

@Override
public String getType() {
  return "NurbsBasis1D";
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
	//return new L2();
	return null;
}

}
