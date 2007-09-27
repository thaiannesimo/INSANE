package PROVISORIO;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.shape.Shape;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IPoint3d;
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
	public static IPoint3d getInversePoint ( Element elm, IPoint3d  inixyz, int step, double tolerance ){ 
		boolean cond;
		double			TOL = 0.000;
		double      				det_jac;         // Jacobian determinant
		IMatrix						nodalCoord;      // Nodal coordinates
		IVector  		xyzaux;          // Nodal coordinates
		IVector   					mapfunc;         // Interpolation functions for map nodes
		IMatrix   					derivmap_rst;    // Local derivs. of map functions
		IPoint3d  		delta_rst;       // Gauss points natural coordinates
		IPoint3d   		gauss_par;       // Gauss points natural coordinates in parent coordenates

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

		delta_rst = new IPoint3d(0,0,0);
		
		gauss_par = inixyz;  // gauss_par.s = gauss_par.t = 0.0;

		cond = false;

		double FnZero = 0.0;
		double norm2;

		for(int j = 0; j < step; j++ ) { 
			
			derivmap_rst = shape.getDerivedShapeFunction(gauss_par.getCoords(), nodalCoord);
			
			IMatrix jacobian = new IMatrix(3,3);
			jacobian.setZero();
			jacobian.mul(derivmap_rst, nodalCoord);
			
			det_jac = jacobian.determinantLU();
			
			invjac = jacobian.inverse();
			
			if ( det_jac == 0.0 ){
//				printf( "\n\n ELEMENT: %4d\n\n", GetLabel( ) );
//				printf( "\t Determinant of Jacobian in the inverse mapping transformation is zero!!!\n\n" );
				delta_rst = new IPoint3d(0,0,0);
			}
			else
			{
				mapfunc = shape.getShapeFunction(gauss_par.getCoords(), nodalCoord );

				// Get the global coordinates
				n = elm.getAnalysisModel().getGeometricOperator(mapfunc);
				
				n.mul(elm.getCartesianNodalCoordsVector());
				
				xyzaux = n.toVector();
				
				double dx = (inixyz.x - xyzaux.getElement(0));
				double dy = (inixyz.y - xyzaux.getElement(1));
				double dz = (inixyz.z - xyzaux.getElement(3));
//
				norm2 = dx * dx + dy * dy + dz * dz;
//
				delta_rst.x = ( invjac.getElement(0, 0) * dx + invjac.getElement(1, 0) * dy + invjac.getElement(2, 0) * dz );
				delta_rst.y = ( invjac.getElement(0, 1) * dx + invjac.getElement(1, 1) * dy + invjac.getElement(2, 1) * dz );
				delta_rst.z = ( invjac.getElement(0, 2) * dx + invjac.getElement(1, 2) * dy + invjac.getElement(2, 2) * dz );

				gauss_par.x += delta_rst.x;
				gauss_par.y += delta_rst.y;
				gauss_par.z += delta_rst.z;
				
				double wa = Math.abs(delta_rst.x) + Math.abs(delta_rst.y) + Math.abs(delta_rst.z);
				double wb = Math.abs(gauss_par.x) + Math.abs(gauss_par.y) + Math.abs(gauss_par.z) + tolerance;
				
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
			
			

			  // else

//			if ( ( gauss_par.r >  1.0  &&  delta_rst.r > 0 )  || ( gauss_par.r < -1.0  &&  delta_rst.r < 0 ) )
//			gauss_par.r -= delta_rst.r;
//			else gauss_par.r += delta_rst.r;

//			if ( ( gauss_par.s >  1.0  &&  delta_rst.s > 0 )  || ( gauss_par.s < -1.0  &&  delta_rst.s < 0 ) )
//			gauss_par.s -= delta_rst.s;
//			else gauss_par.s += delta_rst.s;

//			if ( ( gauss_par.t >  1.0  &&  delta_rst.t > 0 )  || ( gauss_par.t < -1.0  &&  delta_rst.t < 0 ) )
//			gauss_par.t -= delta_rst.t;
//			else gauss_par.t += delta_rst.t;

			

		if ( !cond  &&  FnZero > TOL )
		{
//			printf( "\n\n\t ELEMENT: %4d\n\n", GetLabel( ) );
//			printf( "\t Solution in the inverse mapping transformation don't achieved!!!\n\n" );
//			printf( "\t Tolerância = %E , Erro: %E, Ponto Gauss: %lf\n\n", TOL, FnZero, *&gauss_rst->r );
//			exit(0);
		}

		if ( Math.abs( gauss_par.x ) < TOL  &&  gauss_par.x != 0.0 )
			gauss_par.x = 0.0;
		if ( Math.abs( gauss_par.y ) < TOL  &&  gauss_par.y != 0.0 )
			gauss_par.y = 0.0;
		if ( Math.abs( gauss_par.z ) < TOL  &&  gauss_par.z != 0.0 )
			gauss_par.z = 0.0;

		return( gauss_par );

	}  // End of InverseMapping



}
