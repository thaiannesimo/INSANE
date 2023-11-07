package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;

import java.util.Random;

public class ShapePhaseRotatedHexagon extends ShapePhase {

	
	@Override
	public boolean inShapePhase(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;
		side = side*0.5;
		
		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());
		
		if(dist>side) {
			pertence = false;
			return pertence;
		}
		
		double height = side * Math.sqrt(3) * Math.pow(2, -1);
		double distcomp;
		double delta = (side - height) * Math.pow(30, -1);
		double angleparam = this.getRandomNumber();
		
		double x1 = center.getRepresentation().getCartesianCoords().getX();
		double y1 = center.getRepresentation().getCartesianCoords().getY();
		double x2 = comparative.getRepresentation().getCartesianCoords().getX();
		double y2 = comparative.getRepresentation().getCartesianCoords().getY();

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double angle2 = 0.0;
		if ((Math.abs(Math.toDegrees(angle) - angleparam)) > 180) {
			angle2 = 360.0 + (Math.toDegrees(angle) - angleparam);
		} else {
			angle2 = Math.abs(Math.toDegrees(angle) - angleparam);
		}

		if (angle2 == 0 || angle2 == 60 || angle2 == 120 || angle2 == 180) {
			if (dist > side) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (angle2 == 30 || angle2 == 90 || angle2 == 150) {
			if (dist > height) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (0.0 < angle2 && angle2 < 30.0) {
			distcomp = side - delta * angle2;
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (60.0 < angle2 && angle2 < 90.0) {
			distcomp = side - delta * (angle2 - 60);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (120.0 < angle2 && angle2 < 150.0) {
			distcomp = side - delta * (angle2 - 120);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (30.0 < angle2 && angle2 < 60.0) {
			distcomp = height + delta * (angle2 - 30);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (90.0 < angle2 && angle2 < 120.0) {
			distcomp = height + delta * (angle2 - 90);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		if (150.0 < angle2 && angle2 < 180.0) {
			distcomp = height + delta * (angle2 - 150);
			if (dist > distcomp) {
				pertence = false;
				return pertence;
			}
			return pertence;
		}

		return pertence;

	}
	
	
}
