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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view;

import javax.media.opengl.GLCapabilities;

import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.controller.PostpJOGLController;

/**
 * @author Samuel Penna
 */
public class PostpJOGLView extends IViewJOGL {

	private GeneralInternalInterfacePostpJOGL parent;

	/**
	 * The constructor of this class.
	 * @param parent the interface that contain this view.
	 */
	public PostpJOGLView(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
		super.setViewStateJOGL(new PostpViewStateJOGL());

		GLCapabilities caps = new GLCapabilities();
		caps.setDoubleBuffered(true);
		caps.setPbufferFloatingPointBuffers(true);
		caps.setHardwareAccelerated(true);
		caps.setPbufferFloatingPointBuffers(true);

		DrawingAreaJOGL canvas = new DrawingAreaJOGL(this, caps);

		super.setDrawingAreaJOGL(canvas);
		super.setControllerJOGL(new PostpJOGLController(this));
	}

	/**
	 * Sets coords.
	 * @param x x coord
	 * @param y y coord
	 */
	public void setCoord(String x, String y) {
		this.parent.setCoord(x, y);
	}

	/**
	 * Return the parent interface.
	 * @return the parent interface.
	 */
	public GeneralInternalInterfacePostpJOGL getParent() {
		return parent;
	}

}
