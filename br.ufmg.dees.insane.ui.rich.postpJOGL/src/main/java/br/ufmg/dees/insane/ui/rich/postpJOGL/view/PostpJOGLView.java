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
/*
 * Created on Apr 25, 2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package br.ufmg.dees.insane.ui.rich.postpJOGL.view;

import javax.media.opengl.GLCapabilities;

import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.controller.PostpJOGLController;

/**
 * @author Roque
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class PostpJOGLView extends IViewJOGL{

	private InternalInterfacePostpJOGL parent; 

	public PostpJOGLView(InternalInterfacePostpJOGL parent){
		this.parent = parent;
		super.setViewStateJOGL(new PostpJOGLViewState());

		GLCapabilities caps = new GLCapabilities();
		caps.setDoubleBuffered(true);
		caps.setHardwareAccelerated(true);
		caps.setPbufferFloatingPointBuffers(true);

		DrawingAreaJOGL canvas = new DrawingAreaJOGL(this,caps);

		super.setDrawingAreaJOGL(canvas);
		super.setControllerJOGL(new PostpJOGLController(this));
	}

	public void setCoord(String x, String y){
		this.parent.setCoord(x, y);
	}

	public InternalInterfacePostpJOGL getParent() {
		return parent;
	}

	public void InternalInterfaceSolution(InternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

}
