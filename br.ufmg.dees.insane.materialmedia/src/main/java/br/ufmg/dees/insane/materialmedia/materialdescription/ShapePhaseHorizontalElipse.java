package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class ShapePhaseHorizontalElipse extends ShapePhase {

	private double proportion;
	
	@Override
	public boolean pertence(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());
		double distcomp;

		double cx = center.getRepresentation().getCartesianCoords().getX();
		double cy = center.getRepresentation().getCartesianCoords().getY();
		double xAn = comparative.getRepresentation().getCartesianCoords().getX();
		double yAn = comparative.getRepresentation().getCartesianCoords().getY();

		side = side*0.5;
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
		} else if (m == 0.0) {
			yE = C0;
			xE = aE * Math.sqrt(1 - Math.pow((yE - cy) * Math.pow(bE, -1), 2)) + cx;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
		} else if (Double.isInfinite(m)) {
			xE = cx;
			yE = bE * Math.sqrt(1 - Math.pow((xE - cx) * Math.pow(aE, -1), 2)) + cy;
			lim.setX(xE);
			lim.setY(yE);
			lim.setZ(0.0);
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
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
			distcomp = center.getRepresentation().getCartesianCoords().distance(lim);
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
