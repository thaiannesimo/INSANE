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

package br.ufmg.dees.insane.ui.rich.mesh.view;

import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.mesh.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshJoglController;

import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLProfile;

/**
 * This class makes the view for the preprocessor (adapted do JOGL).
 * 
 * @author Vilela, Carlos & Pitangueira, Roque & Cordeiro, Debora
 * @since 24 July 2009
 */
public class MeshJoglView extends IView {

  private InternalInterfaceMesh parent;

  /**
   * The default constructor.
   * 
   * @param parent A InternalInterfaceMeshJOGL.
   */
  public MeshJoglView(InternalInterfaceMesh parent) {
    this.parent = parent;
    super.setViewState(new MeshJoglViewState());

    // Get the default OpenGL profile, reflecting the best for your running
    // platform
    GLProfile glp = GLProfile.getDefault();
    // Specifies a set of OpenGL capabilities, based on your profile.
    GLCapabilities caps = new GLCapabilities(glp);
    caps.setDoubleBuffered(true);
    caps.setHardwareAccelerated(true);

    DrawingArea canvas = new DrawingArea(this, caps);

    super.setDrawingArea(canvas);
    super.setController(new MeshJoglController(this));

    MeshJoglViewState meshViewState = new MeshJoglViewState();
    // meshViewState.setDistort(false);
    // meshViewState.initMeshVisualizables;
    super.setViewState(meshViewState);

  }

  /**
   * @param x coord x
   * @param y coord y
   * @param z coord z
   */
  public void setCoord(String x, String y, String z) {
    this.parent.setCoord(x, y, z);
  }

  /**
   * Return the parent.
   * 
   * @return the parent
   */
  public InternalInterfaceMesh getParent() {
    return parent;
  }

  /*
   * public InternalInterfaceFramedStaticLinearMesh getParent() { return parent;
   * }
   */
} // end of this class
