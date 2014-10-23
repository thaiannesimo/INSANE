package br.ufmg.dees.insane.ui.rich.meshJOGL.isoparametricMapping.consistence;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;

/**
 * @author gabriel
 * 
 */
public class Divisions {

	/**
	 * @param edge
	 * @return
	 */
	public static int getNumberOfDivisions(Edge edge) {
		if (edge.getValues().containsKey("nDivisions")) {
			return (Integer) edge.getValue("nDivisions");
		} else {
			return 1;
		}
	}

	/**
	 * @param edge
	 * @param divisions
	 */
	public static void setNumberOfDivisions(Edge edge, int divisions) {

		int existingDivisions = getNumberOfDivisions(edge);

		if (divisions != existingDivisions) {

			int ln;
			int rn;

			try {
				ln = edge.getLeftHalfEdge().getLoop().getHalfEdgeList().size();
			} catch (NullPointerException e) {
				ln = 0;
			}

			try {
				rn = edge.getRightHalfEdge().getLoop().getHalfEdgeList().size();
			} catch (NullPointerException e) {
				rn = 0;
			}

			if (ln == 3) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < ln; i++) {
					setNumberOfDivisions(edge.getLeftHalfEdge().getLoop()
							.getHalfEdgeList().get(i).getEdge(), divisions);
				}
			}

			if (ln == 4) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < ln; i++) {
					if ((edge.getLeftHalfEdge().getLoop().getHalfEdgeList()
							.get(i).getEdge().getVStart().isTheSame(edge
							.getVStart()))
							|| (edge.getLeftHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVStart().isTheSame(edge.getVEnd()))
							|| (edge.getLeftHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVEnd().isTheSame(edge.getVStart()))
							|| (edge.getLeftHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVEnd().isTheSame(edge.getVEnd()))) {
					} else {
						setNumberOfDivisions(edge.getLeftHalfEdge().getLoop()
								.getHalfEdgeList().get(i).getEdge(), divisions);
					}

				}
			}

			if (rn == 3) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < rn; i++) {
					setNumberOfDivisions(edge.getRightHalfEdge().getLoop()
							.getHalfEdgeList().get(i).getEdge(), divisions);
				}
			}

			if (rn == 4) {
				edge.setValue("nDivisions", divisions);
				for (int i = 0; i < rn; i++) {
					if ((edge.getRightHalfEdge().getLoop().getHalfEdgeList()
							.get(i).getEdge().getVStart().isTheSame(edge
							.getVStart()))
							|| (edge.getRightHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVStart().isTheSame(edge.getVEnd()))
							|| (edge.getRightHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVEnd().isTheSame(edge.getVStart()))
							|| (edge.getRightHalfEdge().getLoop()
									.getHalfEdgeList().get(i).getEdge()
									.getVEnd().isTheSame(edge.getVEnd()))) {
					} else {
						setNumberOfDivisions(edge.getRightHalfEdge().getLoop()
								.getHalfEdgeList().get(i).getEdge(), divisions);
					}
				}
			}
		}
	}
}

