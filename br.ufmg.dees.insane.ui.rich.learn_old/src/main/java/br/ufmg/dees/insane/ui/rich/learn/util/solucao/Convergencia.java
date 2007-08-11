package br.ufmg.dees.insane.ui.rich.learn.util.solucao;
import br.ufmg.dees.insane.ui.rich.learn.util.util.NotacaoCientifica;

/** Classe para armazenamento de dados da convergencia 
 *  do processamento iterativo
 * 
 * @author Camara, Luciana
 * @since 30/03/05 
 * @version 1.0 */
public class Convergencia {
  
  /** Texto com o processamento */
  protected String logtxt="";
  
  /** Passo atual */
  protected int passo=0;
  
  /** No. maximo de Passos */
  protected int maxpassos;
  
  /** Erro atual */
  protected double erro;
  
  /** Erro maximo admitido */
  protected double maxerro;
  
  /** Grandeza analisada y=f(x) */
  protected double fy;
  
  /** Construtor
   * @param maxpassos No. maximo de passos
   * @param maxerro Erro maximo admitido */
  public Convergencia(int maxpassos,double maxerro) {
    this.maxpassos=maxpassos;
    this.maxerro=maxerro;
  }
  
  /** @return o valor do erro máximo */
  public double getMaxerro() {    return maxerro;  }
  /** @param maxerro O valor do erro máximo */
  public void setMaxerro(double maxerro) {this.maxerro = maxerro;  }
  
  /** @return o valor do erro atual */
  public double getErro() {return erro;  }
  
  /** @param erro O valor do erro atual */
  public void setErro(double erro) {this.erro = erro;  }
  
  /** @return O no. maximo de Passos */
  public int getMaxpassos() {return maxpassos;  }
  
  /** @param maxpassos O no. maximo de Passos */
  public void setMaxpassos(int maxpassos) {this.maxpassos = maxpassos; }
  
  /** @return O passo atual */
  public int getPasso() {return passo;  }
  
  /** @param passo O passo atual */
  public void setPasso(int passo) {this.passo = passo;  }
  
  /** @return O valor da grandeza y=f(x) */
  public double getFy() {return fy;  }
  
  /** @param fy O valor da grandeza y=f(x)*/
  public void setFy(double fy) {this.fy = fy;  }
  /** @return um texto com o Log da Convergencia */
  
  public String getLogtxt() {return logtxt;  }
  
  /** @param txt Texto a ser acrescentado no logtxt */
  public void addLogtxt(String txt) {
    this.logtxt += txt;
  }
  
  /** @return true se atingiu os criterios de convergencia ou 
   * false se nao */
  public boolean AnaliseConvergencia(){    
    if ((Math.abs(this.getErro())<=this.getMaxerro())||(this.getPasso()>=this.getMaxpassos())||(Math.abs(this.getFy())<=this.getMaxerro()))
      return true;
    else return false;
  }
  
  /** @return um texto com os dados da convergencia */
  @Override
public String toString() {
    String txt="Relatorio da iteração: \n\n";
    txt+="Erro máximo admitido= "+NotacaoCientifica.norma(this.maxerro,3);
    txt+="\nNúmero máximo de passos da iteração= "+this.maxpassos+"\n\n";
    txt+=this.getLogtxt();
    return txt;
  }
}
