/*
 * > /*
>  * INSANE - Interactive Structural Analysis Environment
>  *
>  * Copyright (C) 2003-2004
>  * Universidade Federal de Minas Gerais
>  * Escola de Engenharia
>  * Departamento de Engenharia de Estruturas
>  *
>  * Author's email :     insane@dees.ufmg.br
>  * Author's Website :   http://www.dees.ufmg.br/insane
>  *
>  * This program is free software; you can redistribute it and/or
>  * modify it under the terms of the GNU General Public License
>  * as published by the Free Software Foundation; either version 2
>  * of the License, or any later version.
>  *
>  * This program is distributed in the hope that it will be useful,
>  * but WITHOUT ANY WARRANTY; without even the implied warranty of
>  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
>  * GNU General Public License for more details.
>  *
>  * You should have received a copy of the GNU General Public License
>  * along with this program; if not, write to the Free Software
>  * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-
> 1307, USA.
 *
 */
package br.ufmg.dees.insane.ui.rich.learn.learn_view.command;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.draw.Draw;
import br.ufmg.dees.insane.draw.EquationsDraw;
import br.ufmg.dees.insane.draw.GridEquationsDraw;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.EquationsController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since	Junho 2005
 */
public class SetShowSelectedEquationsCommand implements Command{

	private InternalInterfaceLearn intFrame;
	
//*****************************************************************************
	
    /** Creates new AutomaticEquationsCommand */
    public SetShowSelectedEquationsCommand(InternalInterfaceLearn intFrame) {
        this.intFrame = intFrame;
    }
	
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
		FemAssembler fema = (FemAssembler) intFrame.getAssembler();
		EquationsController eq = new EquationsController(intFrame.getView());
		eq.setAssembler(fema);
		intFrame.getView().setController(eq);
		
		((EquationsController) intFrame.getView().getController()).getAssembler().init();
			ArrayList nds = intFrame.getView().getController().getSelection();
			
			ListIterator femnodes = nds.listIterator();
		
			Node node;
			while (femnodes.hasNext()) {
				node = (Node)femnodes.next();
				String gAnlType = ((EquationsController) intFrame.getView().getController()).getModel().getGlobalAnalysisModel().getLabel();
				
				if (!(gAnlType.equals("Grid"))) {
					//Fx equations
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(0) > 0) {
						Draw draw = new EquationsDraw.Out();
						draw.setRepresents(node);
						((EquationsDraw)draw).setValue(10);
						draw.setAngle(node.getAngle()*Math.PI/180);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(0)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
					//Fy equations
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(1) > 0) {
						Draw draw = new EquationsDraw.Out();
						draw.setRepresents(node);
						((EquationsDraw)draw).setValue(10);
						draw.setAngle(Math.toRadians(90) + node.getAngle()*Math.PI/180);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(1)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
					//Mz equations
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(5) > 0) {
						Draw draw = new EquationsDraw.AntiClockwise();
						draw.setRepresents(node);
						((EquationsDraw)draw).setValue(10);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(5)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
				} else {
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(1) > 0) {
						Draw draw = new GridEquationsDraw.Out();
						draw.setRepresents(node);
						((GridEquationsDraw)draw).setValue(10);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(1)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
					//Fy equations
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(3) > 0) {
						Draw draw = new GridEquationsDraw.AntiClockwise();
						draw.setRepresents(node);
						((GridEquationsDraw)draw).setValue(10);
						draw.setAngle(node.getAngle()*Math.PI/180);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(3)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
					//Mz equations
					if (node.getNodeValues(node.EQUATIONS).getIntPointValue(5) > 0) {
						Draw draw = new GridEquationsDraw.AntiClockwise();
						draw.setRepresents(node);
						((GridEquationsDraw)draw).setValue(10);
						draw.setAngle(Math.toRadians(90) + node.getAngle()*Math.PI/180);
						draw.setLabel(String.valueOf(node.getNodeValues(node.EQUATIONS).getIntPointValue(5)));
						((EquationsController) intFrame.getView().getController()).getEquations().add(draw);
					}
				}	
				
				//if ((Controller)parent.getView().getController()).getModel().getGlobalAnalysisModel())
				
				
				//End of adding inelastic Equations
				
				intFrame.getView().getDrawingArea().repaint();
			
			}
			
			intFrame.getView().getController().unSelectAll();
		}
    	
		
//		parent.addToUndo((Command)this.clone());
    
    
//*****************************************************************************
	
    /**
     * Impossible to undo - not implemented.
     */
    public void undo() {}
    
//*****************************************************************************
	
    /**
     * Impossible to redo - not implemented.
     */
    public void redo() {}
	
//*****************************************************************************

}
