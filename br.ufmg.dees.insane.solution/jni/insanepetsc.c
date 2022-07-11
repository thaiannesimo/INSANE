#include <jni.h>
#include <stdio.h>
#include "br_ufmg_dees_insane_solution_step_PetscJNI.h"
#include <petsc.h>
#include <time.h>

extern FormJacobian( SNES, Vec, Mat, Mat, void*);
extern FormFunction( SNES, Vec, Vec, void*);

JNIEXPORT jdoubleArray JNICALL Java_br_ufmg_dees_insane_solution_step_PetscJNI_rslsmethod(
		JNIEnv *env, jobject thisObj, jintArray Aij, jintArray Apj,
		jdoubleArray Axj, jdoubleArray Fj, jdoubleArray aj,
		jdoubleArray inferiorlimitj) {

	//double tempof;
	//time_t t_ini, t_fim;
	//t_ini = time(NULL);

	// Preparing Java Arguments
	jdouble *F = (*env)->GetDoubleArrayElements(env, Fj, 0);
	jdouble *at = (*env)->GetDoubleArrayElements(env, aj, 0);
	jdouble *inferiorlimit = (*env)->GetDoubleArrayElements(env, inferiorlimitj,
			0);
	jint *Ai = (*env)->GetIntArrayElements(env, Aij, 0);
	jint *Ap = (*env)->GetIntArrayElements(env, Apj, 0);
	jdouble *Ax = (*env)->GetDoubleArrayElements(env, Axj, 0);
	int lenF = (*env)->GetArrayLength(env, Fj);

	// Declaring Petsc's Arguments
	SNES snes;
	Vec x, r, xub, xlb, Diagonal;
	Mat J, Jt;
	PetscScalar *array, v, value, b, d, gm[0];

	// Building nonlinear solver
	SNESCreate(PETSC_COMM_SELF, &snes);
	SNESSetType(snes, SNESVINEWTONRSLS);

	// Building residual vector
	VecCreate(PETSC_COMM_SELF, &r);
	VecSetSizes(r, PETSC_DECIDE, lenF);
	VecSetFromOptions(r);

	// Building SNES output vector
	VecCreate(PETSC_COMM_SELF, &x);
	VecSetSizes(x, PETSC_DECIDE, lenF);
	VecSetFromOptions(x);

	// Building upper bound vector
	VecCreate(PETSC_COMM_SELF, &xub);
	VecSetSizes(xub, PETSC_DECIDE, lenF);
	VecSetFromOptions(xub);
	// Setting the value of the upper limit vector equal to 1
	VecSet(xub, 1);

	// Building lower limit vector
	VecCreate(PETSC_COMM_SELF, &xlb);
	VecSetSizes(xlb, PETSC_DECIDE, lenF);
	VecSetFromOptions(xlb);

	// Building vector with size of diagonal matrix kphiphi(cuuFi in Insane) (phase-field matrix)
	VecCreate(PETSC_COMM_SELF, &Diagonal);
	VecSetSizes(Diagonal, PETSC_DECIDE, lenF);
	VecSetFromOptions(Diagonal);

	int d_nnz[lenF];

	for (int row = 0; row < lenF; row++) {
		value = inferiorlimit[row];
		// Setting the value of the lower limit vector
		VecSetValues(xlb, 1, &row, &value, INSERT_VALUES);
		v = at[row];
		// Setting the value of initial guess
		VecSetValues(x, 1, &row, &v, INSERT_VALUES);
		// Setting the value of residual vector
		v = F[row];
		VecSetValues(r, 1, &row, &v, INSERT_VALUES);
		// Setting d_nnz, array containing the number of nonzeros in the various rows
		d_nnz[row] = Ap[row + 1] - Ap[row];
	}

	// Building Jacobian Matrix
	//MatCreate(PETSC_COMM_SELF, &J);
	//MatSetSizes(J, PETSC_DECIDE, PETSC_DECIDE, lenF, lenF);
	MatCreateAIJ(PETSC_COMM_SELF, PETSC_DECIDE, PETSC_DECIDE, lenF, lenF,
			PETSC_DECIDE, d_nnz, PETSC_DECIDE, NULL, &J);
	MatSetFromOptions(J);
	MatSetUp(J);

	// Releasing Java Variables
	(*env)->ReleaseDoubleArrayElements(env, Fj, F, 0);
	(*env)->ReleaseDoubleArrayElements(env, aj, at, 0);
	(*env)->ReleaseDoubleArrayElements(env, inferiorlimitj, inferiorlimit, 0);

	// Setting the upper triangular value of the Jacobin matrix
	for (int coll = 0; coll < lenF; coll++) {
		for (int row = Ap[coll]; row < Ap[coll + 1]; row++) {
			//MatSetValue(J, Ai[row], coll, Ax[row], INSERT_VALUES);
			if (Ai[row] < coll) {
				MatSetValue(J, Ai[row], coll, Ax[row], INSERT_VALUES);
				//MatSetValue(J, coll, Ai[row], Ax[row], INSERT_VALUES);
			}
			if (Ai[row] == coll) {
				MatSetValue(J, Ai[row], coll, Ax[row], INSERT_VALUES);
				break;
			}
		}
	}

	// Assembing Petsc´s Matrix
	MatAssemblyBegin(J, MAT_FINAL_ASSEMBLY);
	MatAssemblyEnd(J, MAT_FINAL_ASSEMBLY);

	// Getting the main diagonal value from matrix J and setting in the Diagonal vector
	MatGetDiagonal(J, Diagonal);
	// Multiplying the Diagonal vector by minus 1
	VecScale(Diagonal, -1);
	// Transposing the Matrix J and setting it to Jt
	MatTranspose(J, MAT_INITIAL_MATRIX, &Jt);
	// Adding matrix J with matrix Jt, putting the result in J
	MatAYPX(J, 1, Jt, DIFFERENT_NONZERO_PATTERN);
	// Subtracting the Diagonal vector from the main diagonal of matrix J. That is, removing the term from the diognal added twice
	MatDiagonalSet(J, Diagonal, ADD_VALUES);

	// Releasing Java Variables
	(*env)->ReleaseIntArrayElements(env, Apj, Ap, 0);
	(*env)->ReleaseIntArrayElements(env, Aij, Ai, 0);
	(*env)->ReleaseDoubleArrayElements(env, Axj, Ax, 0);

	// Setting the residual in the SNES solver
	SNESSetFunction(snes, r, FormFunction, NULL);
	// Setting the Matrix Jacobian in the SNES solver
	SNESSetJacobian(snes, J, J, FormJacobian, NULL);
	// Setting upper and lower limits
	SNESVISetVariableBounds(snes, xlb, xub);
	// Forcing the SNES to perform a single solver step
	SNESSetTolerances(snes, 1.e-20, PETSC_DEFAULT, PETSC_DEFAULT, 500, 2);
	SNESSetFromOptions(snes);

	// Solving the system
	SNESSolve(snes, NULL, x);

	// Getting the output vector
	SNESGetSolution(snes, &x);
	VecGetArray(x, &array);

	// Setting the vector X to A, to be passed to Insane
	jdoubleArray a = (*env)->NewDoubleArray(env, lenF);
	(*env)->SetDoubleArrayRegion(env, a, 0, lenF, array);

	// Destroying Petsc variables
	VecDestroy(&x);
	VecDestroy(&xlb);
	VecDestroy(&xub);
	VecDestroy(&r);
	VecDestroy(&Diagonal);
	MatDestroy(&J);
	MatDestroy(&Jt);
	SNESDestroy(&snes);

	//t_fim = time(NULL);
	//tempof = difftime(t_fim, t_ini);
	//printf("Tempo Total: %.2f\n", tempof);

	return a;
}

JNIEXPORT void JNICALL Java_br_ufmg_dees_insane_solution_step_PetscJNI_petscinitialize(
		JNIEnv *env, jobject thisObj) {
	// Initializing Petsc
	PetscInitializeNoArguments();
}

JNIEXPORT void JNICALL Java_br_ufmg_dees_insane_solution_step_PetscJNI_petscfinalize(
		JNIEnv *env, jobject thisObj) {
	// Finishing Petsc
	PetscFinalize();
}

FormFunction(SNES snes, Vec x, Vec f, void *ctx) {
	return 0;
}

FormJacobian(SNES snes, Vec x, Mat J, Mat B, void *dummy) {
	return 0;
}
