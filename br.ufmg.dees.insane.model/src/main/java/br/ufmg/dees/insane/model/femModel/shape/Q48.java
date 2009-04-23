package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneStressWithDrillingRotation;
import br.ufmg.dees.insane.analysisModel.PolarPlane;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

public class Q48 extends NCSQuadrilateral implements Serializable {
	
	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IVector n = new IVector(12);

//		Q4
/*		double n0 = ((0.25) * (1 - a) * (1 - b));
		double n1 = ((0.25) * (1 + a) * (1 - b));
		double n2 = ((0.25) * (1 + a) * (1 + b));
		double n3 = ((0.25) * (1 - a) * (1 + b));
*/
		
//		Q8
/*		double n0 = ((-0.25) * (1 - a) * (1 - b) * (1 + a + b));
		double n1 = ((0.5) * (1 - (a * a)) * (1 - b)); 
		double n2 = ((0.25) * (1 + a) * (1 - b) * (a - b - 1));
		double n3 = ((0.5) * (1 + a) * (1 - (b * b)));
		double n4 = ((-0.25) * (1 + a) * (1 + b) * (1 - a - b));
		double n5 = ((0.5) * (1 - (a * a)) * (1 + b));
		double n6 = ((-0.25) * (1 - a) * (1 + b) * (1 + a - b));
		double n7 = ((0.5) * (1 - a) * (1 - (b * b)));*/

		//		Q4
				double n0 = ((0.25) * (1 - a) * (1 - b));
				double n1 = ((0.25) * (1 + a) * (1 - b));
				double n2 = ((0.25) * (1 + a) * (1 + b));
				double n3 = ((0.25) * (1 - a) * (1 + b));
		
				
//				Q8
				double n4 = ((-0.25) * (1 - a) * (1 - b) * (1 + a + b));
				double n5 = ((0.5) * (1 - (a * a)) * (1 - b)); 
				double n6 = ((0.25) * (1 + a) * (1 - b) * (a - b - 1));
				double n7 = ((0.5) * (1 + a) * (1 - (b * b)));
				double n8 = ((-0.25) * (1 + a) * (1 + b) * (1 - a - b));
				double n9 = ((0.5) * (1 - (a * a)) * (1 + b));
				double n10 = ((-0.25) * (1 - a) * (1 + b) * (1 + a - b));
				double n11 = ((0.5) * (1 - a) * (1 - (b * b)));
		

		n.setElement(0, n0);
		n.setElement(1, n1);
		n.setElement(2, n2);
		n.setElement(3, n3);
		n.setElement(4, n4);
		n.setElement(5, n5);
		n.setElement(6, n6);
		n.setElement(7, n7);
		n.setElement(8, n8);
		n.setElement(9, n9);
		n.setElement(10, n10);
		n.setElement(11, n11);

		return (n);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		double a = g[0];
		double b = g[1];

		IMatrix dl = new IMatrix(2, 12);

		//derivadas em relacao a xi (a = xi e b = eta)
		
//		Q4
/*		double dl0 = ((0.25) * (-1 + b));
		double dl1 = ((0.25) * (1 - b));
		double dl2 = ((0.25) * (1 + b));
		double dl3 = ((0.25) * (-1 - b));*/
		
//		Q8
/*		double dl0 = (0.25) * (1 - b) * ((2 * a) + b);
		double dl1 = (-1) * (1 - b) * (a);
		double dl2 = (0.25) * (1 - b) * ((2 * a) - b);
		double dl3 = (0.5) * (1 - (b * b));
		double dl4 = (0.25) * (1 + b) * ((2 * a) + b);
		double dl5 = (-1) * (1 + b) * (a);
		double dl6 = (0.25) * (1 + b) * ((2 * a) - b);
		double dl7 = (-0.5) * (1 - (b * b));*/
		
//		Q4
				double dl0 = ((0.25) * (-1 + b));
				double dl1 = ((0.25) * (1 - b));
				double dl2 = ((0.25) * (1 + b));
				double dl3 = ((0.25) * (-1 - b));
				
//				Q8
				double dl4 = (0.25) * (1 - b) * ((2 * a) + b);
				double dl5 = (-1) * (1 - b) * (a);
				double dl6 = (0.25) * (1 - b) * ((2 * a) - b);
				double dl7 = (0.5) * (1 - (b * b));
				double dl8 = (0.25) * (1 + b) * ((2 * a) + b);
				double dl9 = (-1) * (1 + b) * (a);
				double dl10 = (0.25) * (1 + b) * ((2 * a) - b);
				double dl11 = (-0.5) * (1 - (b * b));
		
		
		
		
		//derivadas em relacao a eta (a = xi e b = eta)
		
//		Q4
/*		double dl9 = ((0.25) * (-1 + a));
		double dl10 = ((0.25) * (-1 - a));
		double dl11 = ((0.25) * (1 + a));
		double dl12 = ((0.25) * (1 - a));*/
	
//		Q8
/*		double dl8 = (0.25) * (1 - a) * (a + (2 * b));
		double dl9 = (-0.5) * (1 - (a * a));
		double dl10 = (-0.25) * (1 + a) * (a - (2 * b));
		double dl11 = (-1) * (1 + a) * (b);
		double dl12 = (0.25) * (1 + a) * (a + (2 * b));
		double dl13 = (0.5) * (1 - (a * a));
		double dl14 = (-0.25) * (1 - a) * (a - (2 * b));
		double dl15 = (-1) * (1 - a) * (b);*/
		
//				Q4
						double dl12 = ((0.25) * (-1 + a));
						double dl13 = ((0.25) * (-1 - a));
						double dl14 = ((0.25) * (1 + a));
						double dl15 = ((0.25) * (1 - a));
					
//						Q8
						double dl16 = (0.25) * (1 - a) * (a + (2 * b));
						double dl17 = (-0.5) * (1 - (a * a));
						double dl18 = (-0.25) * (1 + a) * (a - (2 * b));
						double dl19 = (-1) * (1 + a) * (b);
						double dl20 = (0.25) * (1 + a) * (a + (2 * b));
						double dl21 = (0.5) * (1 - (a * a));
						double dl22 = (-0.25) * (1 - a) * (a - (2 * b));
						double dl23 = (-1) * (1 - a) * (b);
				
				
				
		
		//derivadas em relacao a xi na linha 0 da IMatrix
		dl.setElement(0, 0, dl0);
		dl.setElement(0, 1, dl1);
		dl.setElement(0, 2, dl2);
		dl.setElement(0, 3, dl3);
		dl.setElement(0, 4, dl4);
		dl.setElement(0, 5, dl5);
		dl.setElement(0, 6, dl6);
		dl.setElement(0, 7, dl7);
		dl.setElement(0, 8, dl8);
		dl.setElement(0, 9, dl9);
		dl.setElement(0, 10, dl10);
		dl.setElement(0, 11, dl11);
		
		//derivadas em relacao a eta na linha 1 da IMatrix
		dl.setElement(1, 0, dl12);
		dl.setElement(1, 1, dl13);
		dl.setElement(1, 2, dl14);
		dl.setElement(1, 3, dl15);
		dl.setElement(1, 4, dl16);
		dl.setElement(1, 5, dl17);
		dl.setElement(1, 6, dl18);
		dl.setElement(1, 7, dl19);
		dl.setElement(1, 8, dl20);
		dl.setElement(1, 9, dl21);
		dl.setElement(1, 10, dl22);
		dl.setElement(1, 11, dl23);

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		IMatrix natCoords = new IMatrix(2, 4);

		//coordenadas naturais de xi
		natCoords.setElement(0, 0, -1);
		natCoords.setElement(0, 1, 1);
		natCoords.setElement(0, 2, 1);
		natCoords.setElement(0, 3, -1);

		//coodenadas naturais de eta
		natCoords.setElement(1, 0, -1);
		natCoords.setElement(1, 1, -1);
		natCoords.setElement(1, 2, 1);
		natCoords.setElement(1, 3, 1);

		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "Q48";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q48();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new Q48();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {3, 3};
		return a;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 4;
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof PlaneStressWithDrillingRotation) {
			return true;
		}
		return false;
	} 

}
