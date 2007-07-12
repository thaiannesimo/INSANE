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

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.controller.Composable;
import br.ufmg.dees.insane.ui.rich.learn.learn_controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.learn_view.InternalInterfaceLearn;

/**
 * @author Nicoliello, Renata & Pitangueira, Roque
 * @since	Junho 2005
 */
public class ShowSelectedEquationsCommand implements Command {
	
	private InternalInterfaceLearn intFrame;
	
//*****************************************************************************
	
    /** Creates new ElmLiberationsCommand */
    public ShowSelectedEquationsCommand(InternalInterfaceLearn intFrame) {
        this.intFrame = intFrame;
    }
	
//*****************************************************************************
	
	/** Execute method. */
    public void execute() {
    	
//    	EquationComposer equationComposer = new EquationComposer(intFrame.getView(),intFrame.getAssembler());
//		((LearnController)intFrame.getView().getController()).getComposers();
//		((LearnController) intFrame.getView().getController()).getAssembler().init();
    	
		Composable composable = ((LearnController)intFrame.getView().getController()).getComposer("EquationComposer");
		composable.setIsOn(false);
		
		//intFrame.getView().getController().compose();
		intFrame.getView().getDrawingArea().repaint();
    	
    	
//		FemAssembler fema = (FemAssembler) intFrame.getAssembler();
//		
//		ArrayList<Object> selections = intFrame.getView().getController().getSelection(); 
//		
//		EquationsController eq = new EquationsController(intFrame.getView());
//		eq.setAssembler(fema);
//		eq.setSelections(selections);
//		intFrame.getView().setController(eq);
//	
//		//((EquationsController) intFrame.getView().getController()).getAssembler().init();
//		//intFrame.getView().getController().unSelectAll();
//		 //intFrame.getView().getController().compose();
//	//	intFrame.getView().getDrawingArea().removeAll();
//	//	intFrame.getView().getDrawingArea().repaint();
//		SetShowSelectedEquationsCommand setPar = new SetShowSelectedEquationsCommand(intFrame);
//		intFrame.getView().getDrawingArea().setRightClickedCommand(setPar);
//		//intFrame.getView().getDrawingArea().setClickedCommand(new SelectCommand(intFrame));
//		//intFrame.getView().getDrawingArea().setCursor();
//		setPar.execute();
	}
    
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
