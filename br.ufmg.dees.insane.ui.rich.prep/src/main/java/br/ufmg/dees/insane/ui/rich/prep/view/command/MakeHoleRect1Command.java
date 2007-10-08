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

package br.ufmg.dees.insane.ui.rich.prep.view.command;

import java.awt.Point;
import java.util.ResourceBundle;

import javax.swing.JOptionPane;

import br.ufmg.dees.insane.commons.command.CancelCommand;
import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.DrawingArea;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.model.geo.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.model.prep.view.PrepViewState;
import br.ufmg.dees.insane.ui.rich.prep.controller.GeoPrepController;
import br.ufmg.dees.insane.ui.rich.prep.view.InternalInterfacePrep;

/**
 * This commnad defines the main face and the hole bounds.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 04/07/2007
 * @version 04/07/2007
 */
public class MakeHoleRect1Command implements Command, Cloneable {
    
    private InternalInterfacePrep intFrame;
    private GeoPrepController controller;
    private DrawingArea da;
    private Face face1;
    private PrepViewState state;

//  *****************************************************************************
    
    /** This constructor receives an internal frame. */
    public MakeHoleRect1Command(InternalInterfacePrep parent)
    {
        this.intFrame = parent;
    }
	
//  ****************************************************************************
    
    /** The execute method. */
	public void execute()
    {
    	ResourceBundle bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
    	this.da = this.intFrame.getView().getDrawingArea();
    	this.controller = (GeoPrepController)this.intFrame.getView().getController();
    	this.state = (PrepViewState)this.intFrame.getView().getViewState();

    	controller.unSelectAll();
    	
    	state.getVertexVisualizable().setSelectable(false);
    	state.getEdgeVisualizable().setSelectable(false);
    	state.getFaceVisualizable().setSelectable(true);
    	
    	Point p = da.getViewPoint();
    	controller.select(p);
    	
    	if ((controller.getSelection().size() >= 1) && (controller.getSelection().get(0) instanceof Face))
    	{
    		face1 = (Face)controller.getSelection().get(0);;
    		MakeHoleRect2Command cmd = new MakeHoleRect2Command(intFrame);
    		cmd.setMainFace(face1);
    		
        	state.getVertexVisualizable().setSelectable(true);
        	state.getEdgeVisualizable().setSelectable(true);
        	state.getFaceVisualizable().setSelectable(false);

    		// {"cmdMakeHole_msg11", "Desenhe o furo retangular..."},
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMakeHole_msg11"));
    		intFrame.getView().getDrawingArea().setCursor();
    		
    		// {"cmdMakeHole_msg12", "Furo Retangular: indique um canto ou [ bot�o direito para sair]. "},
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(bundle.getString("cmdMakeHole_msg12"));
    		intFrame.getView().getDrawingArea().setClickedCommand(cmd);
    		intFrame.getView().getDrawingArea().setRightClickedCommand(new CancelCommand(intFrame));
    	}
    	else
    	{
    		// {"cmdMakeHole_msg6", "O objeto selecionado n�o � uma face."},
    		String msg = bundle.getString("cmdMakeHole_msg6");
    		((InsaneInterface)intFrame.getOwner()).getStatusBar().addText(msg);
        	JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.WARNING_MESSAGE);
    		
        	state.getVertexVisualizable().setSelectable(true);
        	state.getEdgeVisualizable().setSelectable(true);
        	state.getFaceVisualizable().setSelectable(true);
        	
            CancelCommand cmd = new CancelCommand(intFrame);
            cmd.execute();
    	}
    	
    	state.getVertexVisualizable().setSelectable(true);
    	state.getEdgeVisualizable().setSelectable(true);
    	state.getFaceVisualizable().setSelectable(true);

    }
	
//  ****************************************************************************
	
	 /** The [undo] command - Not implemented yet. */
    public void undo()
    {

    }
    
//*****************************************************************************
	
    /** The [redo] command - Not implemented yet. */
    public void redo()
    {

    }

//  ****************************************************************************    
    
    /** Clone this command. */
	@Override
	public Object clone() {
        try {
        	MakeHoleRect1Command cmd = (MakeHoleRect1Command)super.clone();
            return cmd;
        } catch (CloneNotSupportedException e) {
            throw new Error("Clonning ERROR - This should never happen!");
        }
    }      
    
//  ****************************************************************************
}  // end of this class
