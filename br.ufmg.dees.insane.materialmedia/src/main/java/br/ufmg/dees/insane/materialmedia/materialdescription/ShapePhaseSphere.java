package br.ufmg.dees.insane.materialmedia.materialdescription;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

public class ShapePhaseSphere extends ShapePhase {

	@Override
	public boolean inShapePhase(Degeneration center, Degeneration comparative, double side) {

		boolean pertence = true;

		/*
		IPoint3d p1 = new IPoint3d();
		IPoint3d p2 = new IPoint3d();
		
		p1.setX(center.getRepresentation().getNaturalcoords().getCsi1());
		p1.setY(center.getRepresentation().getNaturalcoords().getCsi2());
		p1.setZ(center.getRepresentation().getNaturalcoords().getCsi3());
		
		p2.setX(comparative.getRepresentation().getNaturalcoords().getCsi1());
		p2.setY(comparative.getRepresentation().getNaturalcoords().getCsi2());
		p2.setZ(comparative.getRepresentation().getNaturalcoords().getCsi3());
		
		double dist = p1.distance(p2);
		*/
		
		double dist = center.getRepresentation().getCartesianCoords()
				.distance(comparative.getRepresentation().getCartesianCoords());
		
		if (dist > side * Math.pow(2, -1)) {
			pertence = false;
			return pertence;
		}

		return pertence;

	}
	
}
