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

package br.ufmg.dees.insane.util;

import br.ufmg.dees.insane.util.geometry.IVolume;

import junit.framework.TestCase;

/**
 * A class representing IVolumeTest.
 * 
 * @author Marcos Fonseca
 * @since 24/06/2005
 */
public class IVolumeTest extends TestCase {

  private IVolume vol;
  private IVolume area;

  /**
   * Constructor for IVolumeTest.
   * 
   * @param arg0
   *          arguments
   */
  public IVolumeTest(String arg0) {
    super(arg0);
  }

<<<<<<< HEAD
=======
  /** {@inheritDoc} */
>>>>>>> refs/heads/style
  @Override
  protected void setUp() throws Exception {
    vol = new IVolume(2, 3, 4);
    area = new IVolume(5, 6);
  }

  /**
   * Class under test for double volume().
   */
  public void testVolume() {
    assertEquals("error", 24, vol.volume(), 0);
  }

  /**
   * Class under test for double volume().
   */
  public void testVolume2() {
    assertEquals("error", 30, area.volume(), 0);
  }

}
