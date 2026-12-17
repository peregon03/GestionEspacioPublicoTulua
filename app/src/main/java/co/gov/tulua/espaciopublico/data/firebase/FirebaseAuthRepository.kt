package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.data.local.session.SessionManager
import co.gov.tulua.espaciopublico.domain.model.AuthCredentials
import co.gov.tulua.espaciopublico.domain.model.AuthResponse
import co.gov.tulua.espaciopublico.domain.model.User
import co.gov.tulua.espaciopublico.domain.model.UserRole
import co.gov.tulua.espaciopublico.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override suspend fun login(credentials: AuthCredentials): Result<AuthResponse> {
        return try {
            val authResult = firebaseAuth
                .signInWithEmailAndPassword(credentials.identifier, credentials.password)
                .await()

            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("No se pudo obtener el usuario"))

            // Leer perfil de Firestore
            val doc = firestore.collection("users").document(uid).get().await()
            val firestoreRole = doc.getString("role")?.let { UserRole.valueOf(it) }
                ?: return Result.failure(Exception("El usuario no tiene rol asignado"))

            // Validar que el rol seleccionado coincida
            if (firestoreRole != credentials.role) {
                firebaseAuth.signOut()
                return Result.failure(
                    Exception("Su cuenta tiene rol ${firestoreRole.name}. Seleccione el rol correcto.")
                )
            }

            val name = doc.getString("name") ?: "Usuario"
            val email = credentials.identifier
            val token = authResult.user?.getIdToken(false)?.await()?.token ?: ""

            val user = User(
                id = uid.hashCode().toLong().and(0x7FFFFFFFL),
                name = name,
                email = email,
                role = firestoreRole,
                token = token,
                refreshToken = uid,
            )

            sessionManager.saveSession(user, token, uid)

            Result.success(AuthResponse(user = user, token = token, refreshToken = uid))
        } catch (e: Exception) {
            Result.failure(Exception(mapFirebaseError(e)))
        }
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        role: UserRole,
    ): Result<AuthResponse> {
        return try {
            val authResult = firebaseAuth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("No se pudo crear el usuario"))

            // Crear perfil en Firestore
            val profile = hashMapOf(
                "name" to name,
                "email" to email,
                "role" to role.name,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            )
            firestore.collection("users").document(uid).set(profile).await()

            val token = authResult.user?.getIdToken(false)?.await()?.token ?: ""

            val user = User(
                id = uid.hashCode().toLong().and(0x7FFFFFFFL),
                name = name,
                email = email,
                role = role,
                token = token,
                refreshToken = uid,
            )

            sessionManager.saveSession(user, token, uid)

            Result.success(AuthResponse(user = user, token = token, refreshToken = uid))
        } catch (e: Exception) {
            Result.failure(Exception(mapFirebaseError(e)))
        }
    }

    override suspend fun refreshToken(refreshToken: String): Result<AuthResponse> {
        return try {
            val fbUser = firebaseAuth.currentUser
                ?: return Result.failure(Exception("No hay sesion activa"))

            val token = fbUser.getIdToken(true).await().token ?: ""
            val uid = fbUser.uid

            val doc = firestore.collection("users").document(uid).get().await()
            val name = doc.getString("name") ?: "Usuario"
            val role = doc.getString("role")?.let { UserRole.valueOf(it) } ?: UserRole.INSPECTOR

            val user = User(
                id = uid.hashCode().toLong().and(0x7FFFFFFFL),
                name = name,
                email = fbUser.email ?: "",
                role = role,
                token = token,
                refreshToken = uid,
            )

            sessionManager.updateTokens(token, uid)

            Result.success(AuthResponse(user = user, token = token, refreshToken = uid))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun forgotPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapFirebaseError(e)))
        }
    }

    override suspend fun resetPassword(token: String, newPassword: String): Result<Unit> {
        // Firebase maneja esto via email link, no se usa directamente
        return Result.success(Unit)
    }

    override suspend fun getCurrentUser(): Result<User> {
        return try {
            val fbUser = firebaseAuth.currentUser
                ?: return Result.failure(Exception("No hay sesion activa"))

            val doc = firestore.collection("users").document(fbUser.uid).get().await()
            val name = doc.getString("name") ?: "Usuario"
            val role = doc.getString("role")?.let { UserRole.valueOf(it) } ?: UserRole.INSPECTOR

            val user = User(
                id = fbUser.uid.hashCode().toLong().and(0x7FFFFFFFL),
                name = name,
                email = fbUser.email ?: "",
                role = role,
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        firebaseAuth.signOut()
        sessionManager.clearSession()
    }

    private fun mapFirebaseError(e: Exception): String {
        val msg = e.message ?: return "Error desconocido"
        val upper = msg.uppercase()
        return when {
            "INVALID_LOGIN_CREDENTIALS" in upper || "INVALID_EMAIL" in upper ->
                "Correo o contrasena incorrectos"
            "WRONG_PASSWORD" in upper ->
                "Contrasena incorrecta. Verifique e intente de nuevo"
            "USER_NOT_FOUND" in upper ->
                "No existe una cuenta con ese correo"
            "USER_DISABLED" in upper ->
                "Esta cuenta ha sido deshabilitada. Contacte al administrador"
            "EMAIL_ALREADY_IN_USE" in upper ->
                "Ya existe una cuenta con ese correo"
            "WEAK_PASSWORD" in upper ->
                "La contrasena debe tener al menos 6 caracteres"
            "TOO_MANY_REQUESTS" in upper ->
                "Demasiados intentos. Intente mas tarde"
            "NETWORK" in upper ->
                "Sin conexion a internet"
            "OPERATION_NOT_ALLOWED" in upper ->
                "Este metodo de autenticacion no esta habilitado"
            "EXPIRED_ACTION_CODE" in upper || "INVALID_ACTION_CODE" in upper ->
                "El enlace ha expirado o no es valido. Solicite uno nuevo"
            "CREDENTIAL_TOO_OLD_LOGIN_AGAIN" in upper || "REQUIRES_RECENT_LOGIN" in upper ->
                "Su sesion ha expirado. Inicie sesion nuevamente"
            "ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" in upper ->
                "Ya existe una cuenta con ese correo usando otro metodo"
            "INVALID_CREDENTIAL" in upper ->
                "Las credenciales proporcionadas no son validas"
            "MISSING_EMAIL" in upper ->
                "Debe ingresar un correo electronico"
            "INTERNAL" in upper ->
                "Ocurrio un error interno. Intente de nuevo"
            else -> "Ocurrio un error inesperado. Intente de nuevo mas tarde"
        }
    }
}
