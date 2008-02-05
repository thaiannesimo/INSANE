/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.ui.rich.learn.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.RotationInY;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Transformation;
import br.ufmg.dees.insane.geometry.geometricTransformations.transformations.Translation;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;
import br.ufmg.dees.insane.ui.rich.learn.view.LearnViewState;

/**
 * SetRotationYCommand is a command that pre-sets the configuration for rotation.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class SetRotationYCommand implements Command {
    
    private InternalInterfaceLearn parent;
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
    public SetRotationYCommand(InternalInterfaceLearn parent) {
    	this.parent = parent;        
    }

	/** {@inheritDoc} */
	@Override
    public void execute() {
		this.parent = (InternalInterfaceLearn) parent.getOwner().getDesktop().getSelectedFrame();
		Vertex baricenter = parent.getView().getController().computeBarycenter();
 	   
    	double t1 = baricenter.getCoords().getX();
    	double t2 = baricenter.getCoords().getY();
    	double t3 = baricenter.getCoords().getZ();
    	
    	Translation translation1 = new Translation(-t1, -t2, -t3);
    	Transformation	rotation = new RotationInY(parent.getAngIncr());
    	Translation	translation2 = new Translation(t1, t2, t3);
        
    	((LearnViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation1);
    	((LearnViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(rotation);
    	((LearnViewState) parent.getView().getViewState()).getGeoTransform().addTransformation(translation2);
    	
    	parent.getView().getController().compose();
    	parent.getView().getDrawingArea().repaint();
    	((InsaneInterface) parent.getOwner()).getStatusBar().addText("Rotations in Y axis.");
     }

	/** {@inheritDoc} */
	@Override
    public void undo() {
    }

	/** {@inheritDoc} */
	@Override
    public void redo() {
    }
}
