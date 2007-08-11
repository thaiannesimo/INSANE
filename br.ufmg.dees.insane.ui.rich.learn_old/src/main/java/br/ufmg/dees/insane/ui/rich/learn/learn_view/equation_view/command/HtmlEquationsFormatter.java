/*
 * HtmlMSFormatter.java
 *
 * Created on November 14, 2001, 8:40 PM
 */

package br.ufmg.dees.insane.ui.rich.learn.learn_view.equation_view.command;

import java.net.URL;

import br.ufmg.dees.insane.ui.rich.learn.learn_view.MatrixSystemFormatter;

/**
 *
 * @author  krishna
 * @version
 */
public class HtmlEquationsFormatter extends MatrixSystemFormatter {
    
   
	private URL arg = ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Eq11.gif");
	private URL arg1 = ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqSel.gif");
	private URL arg2 = ClassLoader.getSystemResource("br/ufmg/dees/insane/images/EqNo.gif");
	
    /** Creates new HtmlMSFormatter */
    public HtmlEquationsFormatter() {
        
    }
    
    
    @Override
	public String format() {
        StringBuffer str = new StringBuffer("<HTML>");
        
        str.append("<HEAD>");
        str.append("<TITLE>INSANE for LEARN HELP</TITLE>");
        str.append("</HEAD>");
        
        str.append("<BODY>");
        str.append("<br>");
        str.append("<H1>INSANE FOR LEARN HELP - VERSION 0.1</H1>");
        str.append("<br>");
        str.append("<H2>EQUATIONS HELP - VERSION 0.1</H2>");
        str.append("<br>");
        str.append("A numeração das equações do modelo se dá de acordo com os graus de liberdade dos elementos e as condições de contorno do problema.");
        
        str.append("<P> Esta numeração interfere diretamente no processo de solução, que poderá ser modificado de acordo com a ordem estabelecida para esta numeração.");
        str.append("<br>");
        str.append("<P> O primeiro botão Automatic Equations  "+"<IMG SRC=" + arg + ">"+"  executa a numeração automática das equações do modelo, sem que o usuário possa interferir na ordem das mesmas.");
        str.append("<br>");
        str.append("<P> O segundo botão Show Selected Equations  "+"<IMG SRC=" + arg1 + ">"+" apenas mostra as equações já numeradas, sem refazer a ordem desta numeração, caso o usuário queira somente observar a numeração já feita.");
        str.append("<br>");
        str.append("<P> O terceiro botão Node By Node Equations  "+"<IMG SRC=" + arg2 + ">"+" possibilita que o usuário selecione a ordem da numeração das equações do modelo e verifique o efeito desta mudança no processo de solução.");
        str.append("<br>");
        
        str.append("</BODY>");
        
        str.append("</HTML>");
        return str.toString();
    }
    
}
