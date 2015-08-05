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
package br.ufmg.dees.insane.ui.rich.crossSection.view;

import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLProfile;

import br.ufmg.dees.insane.commons.view.jogl.DrawingAreaJOGL;
import br.ufmg.dees.insane.commons.view.jogl.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;

/**
 * The view.
 * @author Debora Cordeiro
 *
 */
public class DiscreteCrossSectionView extends IViewJOGL {

	private InternalInterfaceDiscreteCrossSection parent;
	
	/**
	 * The constructor of this class.
	 * @param parent the interface
	 */
	public DiscreteCrossSectionView(InternalInterfaceDiscreteCrossSection parent) {
		this.parent = parent;
		super.setViewStateJOGL(new DiscreteCrossSectionViewState());

		// Get the default OpenGL profile, reflecting the best for your running platform
		GLProfile glp = GLProfile.getDefault();
		// Specifies a set of OpenGL capabilities, based on your profile.
		GLCapabilities caps = new GLCapabilities(glp);
		caps.setDoubleBuffered(true);
		caps.setPBuffer(true);
		caps.setHardwareAccelerated(true);
		caps.setPBuffer(true);

		DrawingAreaJOGL canvas = new DrawingAreaJOGL(this, caps);

		super.setDrawingAreaJOGL(canvas);
		super.setControllerJOGL(new DiscreteCrossSectionController(this));
				
	}

	/**
	 * @return the parent
	 */
	public InternalInterfaceDiscreteCrossSection getParent() {
		return parent;
	}
	
	/**
	 * @param x coord x
	 * @param y coord y
	 * @param z coord z
	 */
	public void setCoord(String x, String y, String z) {
		this.parent.setCoord(x, y, z);
	}

}
