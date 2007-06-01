package br.ufmg.dees.insane.ui.rich.learn.util.matriz;

/** Classe para realizar a fatorizacao LU de uma matriz
 * quadrada n x n 
 * 
 * @author Camara, Luciana
 * @since 07/06/2005
 * @version 1.0 */
public class FatorizacaoLU {
   
  /** fatorarizacao LU pelo metodo de Cholesky
   * A=LU=LLt, onde L é matriz triangular inferior com diagonal positiva 
   * @param A matriz quadrada n x n não singular e SIMETRICA!
  * @return a matriz L 
   * @throws Exception em caso de A nao ser simetrica*/
  public static LU cholesky(double[][]A)throws Exception{
    int n=A.length;
    double[][] mat=new double[n][n];
    if (!eSimetrica(A)) throw new Exception("MATRIZ 'A' NÃO É SIMÉTRICA!!!");    
    //zera matriz mat
    for (int i=0;i<n;i++)
      for (int j=0;j<n;j++)
        mat[i][j]=0;
    //fatorizacao:
    double soma;
    for (int k=0;k<n;k++){
      soma=0;
      for (int s=0;s<k;s++) soma+=Math.pow(mat[k][s],2);
      mat[k][k]=Math.sqrt(A[k][k]-soma);
      for (int i=k+1;i<n;i++){
        soma=0;
        for (int s=0;s<k;s++) soma+=mat[i][s]*mat[k][s];
        mat[i][k]=(A[i][k]-soma)/mat[k][k];
      }
    }    
    LU res=new LU(mat,Matriz.transpostaQ(mat));
    return res;
  }// fim de cholesky
  
  /** verifica se a matriz A é simétrica
   *  @param A matriz a ser verificada
   * @return true se A for simétrica e false se não for */
  public static boolean eSimetrica(double[][]A){
    boolean res=true;
    int n=A.length;
    for (int i=0;i<n;i++)
      for (int j=0;j<n;j++){
        if (A[i][j]!=A[j][i])res=false;
      }
    return res;
  }
  
  /** fatorarizacao LU pelo metodo Generico com lii definido
   * A=LU, onde L é matriz triangular inferior com diagonal positiva 
   * e U é matriz triangular superior com diagonal positiva
   * @param A matriz quadrada n x n não singular.
   * @param c valor da diagonal de L
  * @return um objeto LU com as matrizes L e U */
  public static LU genericoL(double[][]A,double c){
    int n=A.length;
    double[][] matL=new double[n][n];
    double[][] matU=new double[n][n];
    //zera matrizes matL e matU
    for (int i=0;i<n;i++)
      for (int j=0;j<n;j++){
        matL[i][j]=0;
        matU[i][j]=0;
      }
    //  atribui o valor c à diagonal de L
    for (int i=0;i<n;i++)matL[i][i]=c;
    //fatorizacao:
    double soma;
    for (int k=0;k<n;k++){      
      // determinacao dos valores de L
      for (int i=0;i<k;i++) {
        soma=0;        
        for (int j=0;j<i;j++) soma+=matL[k][j]*matU[j][i];
        matL[k][i]=(A[k][i]-soma)/matU[i][i];
      }
      // determinacao dos valores de U
      for (int j=k;j<n;j++){
        soma=0;
        for (int i=0;i<k;i++) soma+=matL[k][i]*matU[i][j];
        matU[k][j]=(A[k][j]-soma)/matL[j][j];
      }
    }
    LU res=new LU(matL,matU);
    return res;
  }// fim de genericoL
  
  /** fatorarizacao LU pelo metodo Generico com uii definido
   * A=LU, onde L é matriz triangular inferior com diagonal positiva 
   * e U é matriz triangular superior com diagonal positiva
   * @param A matriz quadrada n x n não singular.
   * @param c valor da diagonal de U
  * @return um objeto LU com as matrizes L e U */
  public static LU genericoU(double[][]A,double c){
    int n=A.length;
    double[][] matL=new double[n][n];
    double[][] matU=new double[n][n];
    //zera matrizes matL e matU
    for (int i=0;i<n;i++)
      for (int j=0;j<n;j++){
        matL[i][j]=0;
        matU[i][j]=0;
      }
    //  atribui o valor c à diagonal de U
    for (int i=0;i<n;i++)matU[i][i]=c;
    //fatorizacao:
    double soma;
    for (int k=0;k<n;k++){      
      // determinacao dos valores de L
      for (int i=0;i<k+1;i++) {
        soma=0;
        for (int j=0;j<i;j++) soma+=matL[k][j]*matU[j][i];
        matL[k][i]=(A[k][i]-soma)/matU[i][i];
      }
      // determinacao dos valores de U
      for (int j=k+1;j<n;j++){
        soma=0;
        for (int i=0;i<k;i++) soma+=matL[k][i]*matU[i][j];
        matU[k][j]=(A[k][j]-soma)/matL[k][k];
      }
    }
    LU res=new LU(matL,matU);
    return res;
  }// fim de genericoU

}// fim de fatorizacaoLU
