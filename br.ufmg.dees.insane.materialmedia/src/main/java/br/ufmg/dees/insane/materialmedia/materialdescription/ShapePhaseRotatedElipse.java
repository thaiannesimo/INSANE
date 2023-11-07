package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class ShapePhaseRotatedElipse extends ShapePhase {

	private double proportion;
	
	@Override
	public boolean inShapePhase(Degeneration centerOri, Degeneration comparativeOri, double side) {

		boolean pertence = true;

		double angleparam = this.getRandomNumber();
		
		double sin = Math.sin(angleparam * Math.PI * Math.pow(180, -1));
		double cos = Math.cos(angleparam * Math.PI * Math.pow(180, -1));
		
		IPoint3d center = new IPoint3d();
		double centerX = centerOri.getRepresentation().getCartesianCoords().getX()*cos + centerOri.getRepresentation().getCartesianCoords().getY()*sin;
		double centerY = -(1)*centerOri.getRepresentation().getCartesianCoords().getX()*sin + centerOri.getRepresentation().getCartesianCoords().getY()*cos;
		center.setX(centerX);
		center.setY(centerY);
		center.setZ(0.0);
		
		IPoint3d comparative = new IPoint3d();
		double comparativeX = comparativeOri.getRepresentation().getCartesianCoords().getX()*cos+comparativeOri.getRepresentation().getCartesianCoords().getY()*sin;
		double comparativeY = -(1)*comparativeOri.getRepresentation().getCartesianCoords().getX()*sin+comparativeOri.getRepresentation().getCartesianCoords().getY()*cos;
		comparative.setX(comparativeX);
		comparative.setY(comparativeY);
		comparative.setZ(0.0);
		
		double dist = center.distance(comparative);
		double distcomp;
		
		side = side*0.5;
		
		if(dist>side) {
			pertence = false;
			return pertence;
		}
		
		double cx = center.getX();
		double cy = center.getY();
		double xAn = comparative.getX();
		double yAn = comparative.getY();
		
		double aE = side;
		double bE = side* Math.pow(this.getProportion(), -1);
		
		double m = (yAn - cy) * Math.pow(xAn - cx, -1);
		double C0 = cy - m * cx;

		double a = m * m + bE * bE * (Math.pow(aE * aE, -1));
		double b = 2 * m * C0 - 2 * m * cy - 2 * bE * bE * (Math.pow(aE * aE, -1)) * cx;
		double c = C0 * C0 - 2 * C0 * cy + cy * cy - bE * bE + cx * cx * bE * bE * (Math.pow(aE * aE, -1));
		double delta = b * b - 4 * a * c;
		double xR1 = (-b + Math.sqrt(delta)) * Math.pow(2 * a, -1);
		double xE = 0;
		double yE = 0;

		IPoint3d lim = new IPoint3d();

		if (xAn == cx && yAn == cy) {
			return pertence;
		} else if (m == 0.0 || Math.abs(m)<0.001) {
			yE = C0;
			xE = cx+aE;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.distance(lim);
		} else if (Double.isInfinite(m)|| Math.abs(m)>573) {
			xE = cx;
			yE = bE + cy;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.distance(lim);
		} else if (Double.isNaN(xR1)) {
			// Never gonna happen
			pertence = false;
			return pertence;
		} else {
			xE = xR1;
			yE = bE * Math.sqrt(1 - Math.pow((xE - cx) * Math.pow(aE, -1), 2)) + cy;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.distance(lim);
		}

		if (dist > distcomp) {
			pertence = false;
			return pertence;
		}
		
		return pertence;

	}

	public double getProportion() {
		return proportion;
	}

	public void setProportion(double proportion) {
		this.proportion = proportion;
	}
	
}
