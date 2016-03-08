package br.ufmg.dees.insane.model.mesh.transfiniteMapping.mesh;

import java.util.ArrayList;
import java.util.LinkedList;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Group;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Loop;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.geometry.LinearCurve;

public class TMSubDomain {

	private Face newFace;

	public TMSubDomain(Face face) {		
		super();
		
		LinkedList<Edge> initialEdgeList = new LinkedList<Edge>();
		for (int i = 0; i < face.getLoopList().getFirst().getHalfEdgeList().size(); i++) {
			initialEdgeList.add(face.getLoopList().getFirst().getHalfEdgeList().get(i).getEdge());
		}
		
		LinkedList<Curve> curveList = new LinkedList<Curve>();
		
		while (initialEdgeList.size() != 0) {
			if (initialEdgeList.getFirst().getValues().containsKey("group")) {
				Group group = (Group) initialEdgeList.getFirst().getValue("group");
				curveList.add(group);
				initialEdgeList.removeAll(group.getEdgeList());
			} else {
				if (initialEdgeList.getFirst().getShapeCurve() != null) {
					curveList.add(initialEdgeList.getFirst().getShapeCurve());
				} else {
					curveList.add(new LinearCurve(initialEdgeList.getFirst().getVStart().getCoords(), initialEdgeList.getFirst().getVEnd().getCoords()));
				}
				initialEdgeList.remove(0);
			}
		}
		
		ArrayList<Edge> edgeList = new ArrayList<Edge>();
		
		for (int i = 0; i < curveList.size(); i++) {
			curveList.get(i).setNParts(1);
			IPoint3d pIni = curveList.get(i).getDiscrete()[0];
			IPoint3d pEnd = curveList.get(i).getDiscrete()[1];
			edgeList.add(new Edge(new Vertex("", pIni), new Vertex("", pEnd)));
			edgeList.get(edgeList.size() - 1).setShapeCurve(curveList.get(i));
		}
		
		Loop loop = new Loop();
		HalfEdgeDataStructure heds = new HalfEdgeDataStructure();
		loop.setHalfEdgeList(heds.getHalfEdgesToFace(edgeList));
		newFace = new Face("", loop);
	}


	public Face getNewFace() {
		return newFace;
	}

}
