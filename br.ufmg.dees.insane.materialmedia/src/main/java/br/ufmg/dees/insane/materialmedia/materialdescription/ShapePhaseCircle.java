package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class ShapePhaseCircle extends ShapePhase {

	@Override
	public boolean inShapePhase(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());

		if (dist > side * Math.pow(2, -1)) {
			pertence = false;
			return pertence;
		}

		return pertence;

	}
	
}
