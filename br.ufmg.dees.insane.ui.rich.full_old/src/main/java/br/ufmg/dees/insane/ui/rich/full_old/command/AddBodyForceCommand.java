/*
 * This file is part of JMesh.
 *
 * last modified: September 20, 10:00 AM
 *
 */
package br.ufmg.dees.insane.ui.rich.full_old.command;

import java.util.ArrayList;
import java.util.ListIterator;

import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Controller;
import br.ufmg.dees.insane.commons.dialogs.TabbedDialog;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.model.disc.element.ParametricElement;
import br.ufmg.dees.insane.model.disc.element.force.ElementForce;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.model.disc.pointforce.PointForce;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;
import br.ufmg.dees.insane.ui.rich.full_old.dialogs.BodyForcesDialog;

/**
 *
 * @author Pitangueira, Roque & Brugiolo, Marco  
 * @version 0.0.1 Beta 
 */
public class AddBodyForceCommand implements Command, Cloneable {

	private InsaneInternalInterface parent;
	private Controller controller;
	private DrawingArea da;

	/** Creates new AddBodyForceCommand */
	public AddBodyForceCommand(JInternalFrame parent) {
		this.parent = (InsaneInternalInterface)parent;
		controller = this.parent.getController();
		da = this.parent.getDrawing();
	}

	public void execute() {
		ArrayList els = controller.getSelection();
		if ( els.size() < 1 ) {
			controller.selectAll();
			els = controller.getSelection();
		}

		ListIterator elements = els.listIterator();
		while(elements.hasNext()) {
			ParametricElement element = (ParametricElement)elements.next();
			BodyForcesDialog dlg = new BodyForcesDialog(parent, element);
			int retVal = dlg.showDialog();
			if (retVal == TabbedDialog.OK_OPTION){
				int nRow = element.getIncidence().size();
				if ( element.getType(1)=='L' ) {
					if ( element.getType(0)=='T' ) {
						nRow = (int)(((Math.sqrt(1+8*nRow)-1)/2)-1)*3;
					} else {
						nRow = (int)(Math.sqrt(nRow)-1)*4;
					}
				}
				String[][] sForces = dlg.getBodyForce();
				int lb = 0;
				int lb2 = 0;
				for (int count = (nRow - 1); count >= 0; count--) {
					double Fxi = 0;
					double Fyi = 0;
					double Mzi = 0;
					if ( sForces[count][1] != null && sForces[count][1] != "" )
						Fxi = Double.parseDouble( sForces[count][1] );
					if ( sForces[count][2] != null && sForces[count][2] != "" )
						Fyi = Double.parseDouble( sForces[count][2] );
					if ( sForces[count][3] != null && sForces[count][3] != "" )
						Mzi = Double.parseDouble( sForces[count][3] );
					if ( Fxi!=0 || Fyi!=0 || Mzi!=0 ) {
						lb++;
						Node n1 = (Node)element.getIncidence().get(count);
						PointForce p1 = new PointForce();
						p1.setLabel("" + element.getLabel() + ".pf" + lb );
						p1.setCoord( n1.getCoord() );
						p1.setForce(0, Fxi);
						p1.setForce(1, Fyi);
						p1.setForce(5, Mzi);
						ElementForce e1 = new ElementForce();
						lb2++;
						e1.setLabel("" + element.getLabel() + ".ef" + lb2);
						//e1.addPointForce(p1);
						element.add(e1);
					}
				}
				parent.setMessage("Adding Body Force");
			}
		}

		parent.nothingToUndo();
		parent.nothingToRedo();
		controller.unSelectAll();
		//controller.setStatus();
		controller.compose();
		da.repaint();
	}

	public void undo() {
	}

	public void redo() {
	}

	public Object clone() {
		try {
			AddBodyForceCommand cmd = (AddBodyForceCommand)super.clone();
			return cmd;
		}catch (CloneNotSupportedException e) {
			throw new Error("Clonning ERROR - This should never happen!");
		}
	}
}
