package br.ufmg.dees.insane.model.igamodel.shape;

import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.NcsQuadrilateral;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class NurbsBasis2D extends NcsQuadrilateral implements IgaShape {
	
	private int poly;
	
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN, IMatrix cE, IVector wE) {
		
		IVector Bb = this.getBernesteinBivariate(g);
		
		IMatrix cET=cE.transpose3();
		IVector wB = cET.mul(wE);	

		double WB=IVector.mul(Bb, wB);
		
		IMatrix WW = new IMatrix(wE.getSize(),wE.getSize());
		
		WW.setVectorAsPrincipalDiagonal(wE);
		
		IMatrix WWcE = WW.mul2(cE);
		
		IVector WWcEBbT = WWcE.mul(Bb);

		IVector Nurbs = WWcEBbT.scale2(1/WB);
		
		return Nurbs;
	}
	
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN, IMatrix cE, IVector wE) {
		 
		IVector Bb = this.getBernesteinBivariate(g);
		IMatrix dBb=this.getBernesteinDerivedBivariate(g);
			
		IMatrix cET=cE.transpose3();
		IVector wB = cET.mul(wE);
		

		double WB=IVector.mul(Bb, wB);
		double dWbxi = IVector.mul(dBb.getRowInVectorForm(0), wB);
		double dWbeta = IVector.mul(dBb.getRowInVectorForm(1), wB);
		
		double WB2 = WB*WB;
		double WBInverse = 1/WB;
		double WB2Inverse = 1/WB2;
		
		IMatrix DerivedNurbs = new IMatrix(2,wE.getSize());
		
		IMatrix WW = new IMatrix(wE.getSize(),wE.getSize());
		
		WW.setVectorAsPrincipalDiagonal(wE);
		
		IMatrix WWcE = WW.mul2(cE);
		
		IVector WWcEdB1 = WWcE.mul(dBb.getRowInVectorForm(0));
		
		IVector dWbxiBb = Bb.scaleVector(dWbxi) ;
		
		IVector dR1 = (WWcEdB1.scaleVector(WBInverse)).sub2(dWbxiBb.scaleVector(WB2Inverse));
		
		IVector WWcEdB2 = WWcE.mul(dBb.getRowInVectorForm(1));
		
		IVector dWbetaBb = Bb.scaleVector(dWbeta) ;
		
		IVector dR2 = (WWcEdB2.scaleVector(WBInverse)).sub2(dWbetaBb.scaleVector(WB2Inverse));

		DerivedNurbs.setRow(0, dR1);
		DerivedNurbs.setRow(1, dR2);
		
		return DerivedNurbs;
	 }
	 
	@Override
	public IMatrix getNaturalNodalCoords() {
		
	   if (this.getPoly()==1) {
			
		   IMatrix natCoords = new IMatrix(2, 4);
		
		   // coordenadas naturais de xi
		   natCoords.setElement(0, 0, -1);
		   natCoords.setElement(0, 1, 1);
		   natCoords.setElement(0, 2, -1);
		   natCoords.setElement(0, 3, 1);
		
		   // coordenadas naturais de eta
		   natCoords.setElement(1, 0, -1);
		   natCoords.setElement(1, 1, -1);
		   natCoords.setElement(1, 2, 1);
		   natCoords.setElement(1, 3, 1);
		
		   return natCoords;
		}
	   if (this.getPoly()==2) {
	      
       IMatrix natCoords = new IMatrix(2, 9);
    
       // coordenadas naturais de xi
       natCoords.setElement(0, 0, -1);
       natCoords.setElement(0, 1, 0);
       natCoords.setElement(0, 2, 1);
       natCoords.setElement(0, 3, -1);
       natCoords.setElement(0, 4, 0);
       natCoords.setElement(0, 5, 1);
       natCoords.setElement(0, 6, -1);
       natCoords.setElement(0, 7, 0);
       natCoords.setElement(0, 8, 1);
    
       // coordenadas naturais de eta
       natCoords.setElement(1, 0, -1);
       natCoords.setElement(1, 1, -1);
       natCoords.setElement(1, 2, -1);
       natCoords.setElement(1, 3, 0);
       natCoords.setElement(1, 4, 0);
       natCoords.setElement(1, 5, 0);
       natCoords.setElement(1, 6, 1);
       natCoords.setElement(1, 7, 1);
       natCoords.setElement(1, 8, 1);
    
       return natCoords;
    }
	   
		return null;
    }
	
	@Override
	public String getType() {
	  return "NurbsBasis2D";
	}
	
	public IVector getBernesteinX (double[]g)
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
	
	public IVector getBernesteinY (double[]g)
	{
	
		 double a = g[1];
		 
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
	
	public IVector getBernesteinBivariate(double [] g) {
		
		int poly=this.getPoly();
		
		IVector Bbxi= this.getBernesteinX(g);
		IVector Bbeta=this.getBernesteinY(g);
		
		IVector Bb = new IVector((poly+1)*(poly+1));
		Bb.zero();
		
		/*Bb.setElement(0, Bbxi.getElement(0)*Bbeta.getElement(0));
		Bb.setElement(1, Bbxi.getElement(1)*Bbeta.getElement(0));
		Bb.setElement(2, Bbxi.getElement(1)*Bbeta.getElement(1));
		Bb.setElement(3, Bbxi.getElement(0)*Bbeta.getElement(1));*/
		
		int k=0;
		
		for(int j=0;j<poly+1;j++)
		{
			for(int i=0;i<poly+1;i++)
			{
				double basis=Bbxi.getElement(i)*Bbeta.getElement(j);
				Bb.setElement(k, basis);			
				k=k+1;
			}
		}
				
		return Bb;
	}
	
	public IVector getBernesteinDerivedX(double []g)
	{
	 double a = g[0];
		 
		 int poly=this.getPoly();
		 
		 IVector Bb = new IVector(poly+1);
		 IVector dB = new IVector(poly+1);
		 
		 Bb.zero();
		 dB.zero();
		 
		 Bb.setElement(0, 1);
		 
		 for (int p=1;p<=poly;p++) {
			 
			 for(int i=p+1;i>=2;i--)
			 {
					double derivedBasis = 0.5*p*(Bb.getElement(i-2)-Bb.getElement(i-1));
					dB.setElement(i-1, derivedBasis);
				double basis=0.5*(1-a)*Bb.getElement(i-1)+0.5*(1+a)*Bb.getElement(i-2);
				Bb.setElement(i-1, basis);
				
	
			 }
			 double derivedBasis = -0.5*p*Bb.getElement(0);
			 dB.setElement(0,derivedBasis);
			 double basis=0.5*(1-a)*Bb.getElement(0);
			 Bb.setElement(0, basis); 
	
		 }
	
		return dB;
	}
	
	public IVector getBernesteinDerivedY(double []g)
	{
	 double a = g[1];
		 
		 int poly=this.getPoly();
		 
		 IVector Bb = new IVector(poly+1);
		 IVector dB = new IVector(poly+1);
		 
		 Bb.zero();
		 dB.zero();
		 
		 Bb.setElement(0, 1);
		 
		 for (int p=1;p<=poly;p++) {
			 
			 for(int i=p+1;i>=2;i--)
			 {
				 double derivedBasis = 0.5*p*(Bb.getElement(i-2)-Bb.getElement(i-1));
				 dB.setElement(i-1, derivedBasis); 
				 
				double basis=0.5*(1-a)*Bb.getElement(i-1)+0.5*(1+a)*Bb.getElement(i-2);
				Bb.setElement(i-1, basis);

			 }
			 
			 double derivedBasis = -0.5*p*Bb.getElement(0);
			 dB.setElement(0,derivedBasis);
			 double basis=0.5*(1-a)*Bb.getElement(0);
			 Bb.setElement(0, basis);
	
		 }
	
		return dB;
	}
	
	public IMatrix getBernesteinDerivedBivariate(double [] g) {
		
		int poly=this.getPoly();
		
		IVector Bbxi = this.getBernesteinX(g);
		IVector dBxi = this.getBernesteinDerivedX(g);
		
		IVector Bbeta = this.getBernesteinY(g);
		IVector dBeta = this.getBernesteinDerivedY(g);
		
		IVector Bb = new IVector((poly+1)*(poly+1));
		Bb.zero();
		
		IMatrix dB = new IMatrix(2,(poly+1)*(poly+1));
		dB.setZero();
		
	/*	Bb.setElement(0, Bbxi.getElement(0)*Bbeta.getElement(0));
		Bb.setElement(1, Bbxi.getElement(1)*Bbeta.getElement(0));
		Bb.setElement(2, Bbxi.getElement(1)*Bbeta.getElement(1));
		Bb.setElement(3, Bbxi.getElement(0)*Bbeta.getElement(1));
		
		dB.setElement(0,0,dBxi.getElement(0)*Bbeta.getElement(0));
		dB.setElement(1,0,Bbxi.getElement(0)*dBeta.getElement(0));
		
		
		dB.setElement(0,1,dBxi.getElement(1)*Bbeta.getElement(0));
		dB.setElement(1,1,Bbxi.getElement(1)*dBeta.getElement(0));
		
		
		dB.setElement(0,2,dBxi.getElement(1)*Bbeta.getElement(1));
		dB.setElement(1,2,Bbxi.getElement(1)*dBeta.getElement(1));
		
		dB.setElement(0,3,dBxi.getElement(0)*Bbeta.getElement(1));
		dB.setElement(1,3,Bbxi.getElement(0)*dBeta.getElement(1));*/
		
		int k=0;
		
		for(int j=0;j<poly+1;j++)
		{
			for(int i=0;i<poly+1;i++)
			{
				double basis=Bbxi.getElement(i)*Bbeta.getElement(j);
				Bb.setElement(k, basis);
				
				double derivedBasis1 = dBxi.getElement(i)*Bbeta.getElement(j);
				dB.setElement(0, k, derivedBasis1);
				
				double derivedBasis2 = Bbxi.getElement(i)*dBeta.getElement(j);
				dB.setElement(1, k, derivedBasis2);
				
				k=k+1;
			}
		}

		return dB;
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
		int degree = this.getPoly();
		int numberOfNodes = (degree+1)*(degree+1);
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
		System.out.println("Olhar getLinesShape NurbsBasis2D");
	  
	  return new L2();
		//return null;
	}
	
	public int getPoly() {
		return poly;
	}
	
	public void setPoly(int poly) {
		this.poly = poly;
	}
		
}
