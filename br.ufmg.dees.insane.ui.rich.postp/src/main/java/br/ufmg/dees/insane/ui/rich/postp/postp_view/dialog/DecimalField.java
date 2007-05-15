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

package br.ufmg.dees.insane.ui.rich.postp.postp_view.dialog;

import java.awt.Toolkit;
import java.text.NumberFormat;
import java.text.ParseException;

import javax.swing.JTextField;

/**
 * A class representing a field for decimal numbers.
 * For example:
 * <pre>
 *    DecimalField field = new DecimalField(10.25, 8, f);
 *    panel.add(field);
 * </pre>
 *
 * @see    javax.swing.JTextField
 */
public class DecimalField extends JTextField {
	
    /**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 1L;
	/**
     * The number formater
     */
    private NumberFormat format;
	
//*****************************************************************************
	
    /**
     * Constructor method.
     *
     * @param    value    The field value.
     * @param    columns  The number os columns to show.
     * @param    f        The number formater.
     */
    public DecimalField(double value, int columns, NumberFormat f) {
        super(columns);
        format = f;
        setValue(value);
    }
	
    public DecimalField(){
    	
    }
//*****************************************************************************
	
    /**
     * Returns the field value - A double.
     *
     * @return   The field value.
     */
    public double getValue() {
        double retVal = 0.0;
		
        try {
			
			String str = getText();
			int ePos = 0;
			ePos = str.indexOf('e');
			if (ePos == -1)
				ePos = str.indexOf('E');
			if (ePos == -1) {
				retVal = format.parse(getText()).doubleValue();
			} else if (ePos == 0) {
				String str2 = str.substring(1);
				double val = Math.pow(10, Integer.parseInt(str2));
				String str3 = String.valueOf(val);
				retVal = format.parse(str3).doubleValue();
			}else {
				String str1 = str.substring(0, ePos);
				String str2 = str.substring(ePos+1);
				double val = Double.parseDouble(str1) * Math.pow(10, Integer.parseInt(str2));
				String str3 = String.valueOf(val);
				retVal = format.parse(str3).doubleValue();
			}
			
		} catch (ParseException e) {
            Toolkit.getDefaultToolkit().beep();
            setText("Invalid Data");
		} catch (NumberFormatException e) {
			Toolkit.getDefaultToolkit().beep();
			setText("Invalid Data");
		}
        return retVal;
    }
	
//*****************************************************************************
	
    /**
     * Sets the field value - A double.
     *
     * @param    value  The desired value to set.
     */
    public void setValue(double value) {
        setText(format.format(value));
    }

	public NumberFormat getFormat() {
		return format;
	}

	public void setFormat(NumberFormat format) {
		this.format = format;
	}
	
	public void removeListeners(){
    	for(int i = 0;i<this.getActionListeners().length;i++){
    		this.removeActionListener(this.getActionListeners()[i]);
    	}
    }
	
//*****************************************************************************
}
