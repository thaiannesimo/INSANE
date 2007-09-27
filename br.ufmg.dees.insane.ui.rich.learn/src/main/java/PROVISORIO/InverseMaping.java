package PROVISORIO;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

public class InverseMaping {


	/**
	 * 
	 * 
	 * @param xyz
	 * @param step
	 * @param tolerance
	 * @return
	 */
	public static IVector getInversePoint ( Element elm, IVector  inixyz, int step, double tolerance ){ 
		
		boolean cond;
		double			TOL = 0.000;
		double      				det_jac;         // Jacobian determinant
		IMatrix						nodalCoord;      // Nodal coordinates
		IVector  		xyzaux;          // Nodal coordinates
		IVector   					mapfunc;         // Interpolation functions for map nodes
		IMatrix   					derivmap_rst;    // Local derivs. of map functions
		IVector  		delta_rst;       // Gauss points natural coordinates
		IVector   		gauss_par;       // Gauss points natural coordinates in parent coordenates

		IMatrix invjac =  new IMatrix(3,3);    // Jacobian Inverse matrix

		Shape shape = elm.getShape();

		// ******          Embedded  bar Element      *******

		// Get number of map nodes from element shape class for element parent


		// Get memory for nodes coordinates

		nodalCoord = elm.getCartesianNodalCoordsMatrix();
		
		double[] nc = new double[3];

		// Get map functions

		mapfunc = shape.getShapeFunction(nc, nodalCoord );

		// Get the global coordinates
		IMatrix n = elm.getAnalysisModel().getGeometricOperator(mapfunc);
		
		n.mul(elm.getCartesianNodalCoordsVector());
		

		// ******          Element  Parent            *******

		// Get memory for local derivatives of map functions

		derivmap_rst = shape.getDerivedShapeFunction(nc, nodalCoord);
		
		
		// Get memory for nodes coordinates of the parent element

		//coord_parent = elm.getNodalPointDualInternalVariables();

		// Get element coordinates to Element parent

		delta_rst = new IVector(derivmap_rst.getNumRow());
		delta_rst.zero();
		
		gauss_par = new IVector(derivmap_rst.getNumRow());
		gauss_par.zero();
		
		cond = false;

		double FnZero = 0.0;
		double norm2;

		for(int j = 0; j < step; j++ ) { 
			
			derivmap_rst = shape.getDerivedShapeFunction(gauss_par.toDoubleArray(), nodalCoord);
			
			derivmap_rst.mul(nodalCoord);
			
			IMatrix jacobian = derivmap_rst;
			
			det_jac = jacobian.determinantLU();
			
			invjac = jacobian.inverse();
			
			if ( det_jac == 0.0 ){
//				printf( "\n\n ELEMENT: %4d\n\n", GetLabel( ) );
//				printf( "\t Determinant of Jacobian in the inverse mapping transformation is zero!!!\n\n" );
				delta_rst = new IVector(derivmap_rst.getNumRow());
				delta_rst.zero();
			}
			else
			{
				
				xyzaux = elm.getCartesianPointCoords(gauss_par.toDoubleArray());
				
				IVector INITIALxyzaux =  new IVector(invjac.getNumRow());
				
				IVector initial = new IVector(invjac.getNumRow());
				
				for(int i = 0; i < initial.getSize(); i++){
					initial.setElement(i, inixyz.getElement(i));
					INITIALxyzaux.setElement(i, xyzaux.getElement(i));
				}
				
				initial.sub(INITIALxyzaux);
				
				IVector delta = initial;

				norm2 = delta.norm();

				invjac.transpose();
				
				delta_rst = invjac.mul(delta);
				
				gauss_par.add(delta_rst);
				
				double wa = 0.0;
				double wb = 0.0;
				
				for(int i = 0; i < derivmap_rst.getNumRow(); i++){
					wa += Math.abs(delta_rst.getElement(i));
					wb += Math.abs(gauss_par.getElement(i));
				}
				
				double RelErr;
				RelErr  = wa / wb;
				FnZero  = Math.sqrt( norm2 );

				if ( ( RelErr < TOL )  ||  ( FnZero < TOL ) )
				{
					cond = true;
					break;
				}
			}
		}
			
		for(int i = 0; i < derivmap_rst.getNumRow(); i++){
			if ( Math.abs( gauss_par.getElement(i) ) < TOL  &&  gauss_par.getElement(i) != 0.0 )
				gauss_par.setElement(i, 0.0);
		}

		return( gauss_par );

	}  // End of InverseMapping



}
