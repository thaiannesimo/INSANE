
def getStressPredicted(element, regressor):
    
    stress_test =[]
    strain_test=[]
    
    x_test = element[['Stress_Sxx','Stress_Syy','Stress_Sxy','Strain_exx','Strain_eyy', 'Strain_exy',
          'HStress_Sxx','HStress_Syy','HStress_Sxy','HStrain_exx','HStrain_eyy', 'HStrain_exy',
          'D_Strain_exx','D_Strain_eyy','D_Strain_exy']].values
    
    incr_strain_test = element[['D_Strain_exx','D_Strain_eyy','D_Strain_exy']].values
    previous_stress = element[['Stress_Sxx','Stress_Syy','Stress_Sxy','Strain_exx']].values
    previous_strain = element[['Strain_exx','Strain_eyy', 'Strain_exy']].values
    y_test = regressor.predict(x_test)
    
    for i in range(len(y_test)):
        stress_test.append([previous_stress[i][0]+y_test[i][0],
                           previous_stress[i][1]+y_test[i][1],
                           previous_stress[i][2]+y_test[i][2]])

        strain_test.append([previous_strain[i][0]+incr_strain_test[i][0],
                         previous_strain[i][1]+incr_strain_test[i][1],
                         previous_strain[i][2]+incr_strain_test[i][2]])
    
    #stress_test_print = pd.DataFrame(data = np.array(stress_test),columns=('Stress_Sxx','Stress_Syy','Stress_Sxy'))
    #strain_test_print = pd.DataFrame(data = np.array(strain_test),columns=('Strain_exx','Strain_eyy','Strain_exy'))
    
    #PredictedValue = pd.concat([strain_test_print,stress_test_print], axis=1, sort=False) #Joining Tables
    #PredictedValue.to_csv(path_or_buf = 'C:/Users/LENOVO/OneDrive/Mestrado/DEFESA/MLP/JEP_Predictions.csv',index=False)
    
    return stress_test

