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

package br.ufmg.dees.insane.drawingAreaJOGL.command;

import javax.media.opengl.GL;
import javax.swing.JInternalFrame;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;

/**
 * This is a class to set the view plan to the XZ plan (adapted for OpenGL).
 * @author Carlos Belem, Samuel Penna, Roque Pitangueira
 * @since 2 June 2009
 */
public class SetPlanXZCommandJOGL implements Command {
	
	private InternalInterface parent;
	
	/**
	 * The constructor.
	 * @param parent The JFrame parent.
	 */
	public SetPlanXZCommandJOGL(JInternalFrame parent) {
		this.parent = (InternalInterface) parent;
	}
	
	/**
	 * The default constructor.
	 */
	public SetPlanXZCommandJOGL() {
	}
	
	/**
	 * The execute method.
	 */
	public void execute() {
		GL gl = ((IViewJOGL) parent.getView()).getDrawingAreaJOGL().getGL();
		
		gl.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
		
		gl.glPushMatrix();
		
		gl.glOrtho(0, 256, 0, 256, -1, 1);
		gl.glMatrixMode(GL.GL_PROJECTION);
		gl.glLoadIdentity();
		gl.glMatrixMode(GL.GL_MODELVIEW);
		gl.glLoadIdentity();
		gl.glRotatef(30.0f, 1.0f, 0.0f, 0.0f);
		
		gl.glPopMatrix();
		
		
		
//		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().clearTransformation();
//		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().addTransformation(new Axonometric(0, 0));
//		
//		ControllerJOGL controller = ((IViewJOGL) parent.getView()).getControllerJOGL();
//		controller.computeBarycenter();
//		
//		double t1 = controller.getBarycenter().getCoords().getX();
//		double t2 = controller.getBarycenter().getCoords().getY();
//		double t3 = controller.getBarycenter().getCoords().getZ();
//		
//		Translation translation1 = new Translation(-t1, -t2, -t3);
//		RotationInX rotation1 = new RotationInX(-90);
//		Translation translation2 = new Translation(t1, t2, t3);
//		
//		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().addTransformation(translation1);
//		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().addTransformation(rotation1);
//		((IViewJOGL) parent.getView()).getViewStateJOGL().getGeoTransform().addTransformation(translation2);
//		
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().recompose();
		((IViewJOGL) parent.getView()).getDrawingAreaJOGL().display();
	}
	
	/**
	 * Impossible to undo - Not implemented.
	 */
	public void undo() {
	}
	
	/**
	 * Impossible to redo - Not implemented.
	 */
	public void redo() {
	}
	
	/**
	 * Gets the parent InternalInterface of the command.
	 * @return return the parent InternalInterface of the command
	 */
	public InternalInterface getParent() {
		return parent;
	}
	
	/**
	 * Sets the parent InternalInterface of the command.
	 * @param parent The parent InternalInterface to be set
	 */
	public void setParent(InternalInterface parent) {
		this.parent = parent;
	}
	
}
