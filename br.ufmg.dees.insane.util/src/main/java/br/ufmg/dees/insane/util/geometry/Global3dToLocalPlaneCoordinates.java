/**
 * 
 */
package br.ufmg.dees.insane.util.geometry;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class computes the rotation matrix between a global and a 
 * local coordinates systems, for a plane element in space. The global 
 * coordinates are three-dimensional coordinates in an orthonormal 
 * frame, while the local coordinates are also three-dimensional coordinates 
 * in an orthonormal frame, with the local x and y axes parallel to the plane 
 * of the element, and the local z axis normal to the plane of the element. 
 * The rotation matrix doesn't perform a translation, i.e. the z-coordinate 
 * of a vector in the local coordinates system is not zero. 
 * 
 * @author Lapo Gori
 * @since january 2021
 *
 */
public class Global3dToLocalPlaneCoordinates {

	private static final double toll = 1.0e-12;

	/**
	 * Return the rotation matrix to a local coordinates system where the 
	 * local x axis is the intersection of the plane of the element with the 
	 * global XY plane.
	 * @param cN a matrix containing, in each row, the global coordinates of one of 
	 * the nodes of the element
	 * @return the rotation matrix
	 */
	public static IMatrix getLocalPlaneCoordinatesRotationMatrixXYIntersection(IMatrix cN) {

		/*
		 * Get the normal vector, as the cross-product of two vectors built 
		 * on the sides of the element, with origin at the same node.
		 */
		int m = cN.getNumRow() - 1;
		//Origin node
		double xi = cN.getElement(0, 0);
		double yi = cN.getElement(0, 1);
		double zi = cN.getElement(0, 2);
		//First vector
		IVector v1 = new IVector(3);
		v1.setElement(0, cN.getElement(1, 0) - xi);
		v1.setElement(1, cN.getElement(1, 1) - yi);
		v1.setElement(2, cN.getElement(1, 2) - zi);
		//Second node
		IVector v2 = new IVector(3);
		v2.setElement(0, cN.getElement(m, 0) - xi);
		v2.setElement(1, cN.getElement(m, 1) - yi);
		v2.setElement(2, cN.getElement(m, 2) - zi);
		//Unscaled normal vector
		IVector vz = new IVector(3);
		vz.cross(v1, v2);
		//Unitary normal vector
		vz.scale(1.0 / vz.norm());

		/*
		 * Check for special cases. 
		 * 1. vz = (0 0 1) => vx = (1 0 0), vy = (0 1 0)
		 * 2. vz = (0 0 -1) => vx = (1 0 0), vy = (0 -1 0)
		 * 3. vz = (0 a b) => vx = (1 0 0), vy = (0 b -a)
		 * 4. vz = (a 0 b) => vx = (0 1 0), vy = (-b 0 a)
		 * 5. Otherwise vx and vy are calculated with the general expressions
		 */
		IVector vx = new IVector(3);
		IVector vy = new IVector(3);
		if (Math.abs(vz.getElement(0)) <= toll && Math.abs(vz.getElement(1)) <= toll) {
			if (vz.getElement(2) > 0.0) {//1
				double[] vxArray = {1.0, 0.0, 0.0};
				double[] vyArray = {0.0, 1.0, 0.0};
				vx.set(vxArray);
				vy.set(vyArray);
			} else if (vz.getElement(2) < 0.0) {//2
				double[] vxArray = {1.0, 0.0, 0.0};
				double[] vyArray = {0.0, -1.0, 0.0};
				vx.set(vxArray);
				vy.set(vyArray);
			}
		} else if (Math.abs(vz.getElement(0)) <= toll 
				&& Math.abs(vz.getElement(1)) > toll) {//3
			double[] vxArray = {1.0, 0.0, 0.0};
			double[] vyArray = {0.0, vz.getElement(2), -vz.getElement(1)};
			vx.set(vxArray);
			vy.set(vyArray);
		} else if (Math.abs(vz.getElement(0)) > toll 
				&& Math.abs(vz.getElement(1)) <= toll) {//4
			double[] vxArray = {0.0, 1.0, 0.0};
    		double[] vyArray = {-vz.getElement(2), 0.0, vz.getElement(0)};
    		vx.set(vxArray);
    		vy.set(vyArray);
		} else {
			vx.setElement(0, 1.0 / Math.sqrt(1.0 + 
					Math.pow(vz.getElement(0) / vz.getElement(1), 2.0)));
			vx.setElement(1, -vx.getElement(0) * vz.getElement(0) / vz.getElement(1));
			vy.cross(vz, vx);
		}
		
		IMatrix rotationMatrix = new IMatrix(3, 3);
		rotationMatrix.setRow(0, vx);
		rotationMatrix.setRow(1, vy);
		rotationMatrix.setRow(2, vz);

		return rotationMatrix;

	}

}
