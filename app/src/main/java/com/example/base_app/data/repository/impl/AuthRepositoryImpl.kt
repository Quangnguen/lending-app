package com.example.base_app.data.repository.impl

import android.util.Log
import com.example.base_app.data.ApiClient
import com.example.base_app.data.local.dao.UserDao
import com.example.base_app.data.remote.dto.LoginRequestDto
import com.example.base_app.data.remote.dto.RegisterRequestDto
import com.example.base_app.domain.model.User
import com.example.base_app.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    companion object {
        private const val TAG = "AuthRepositoryImpl"
    }

    override suspend fun registerUser(email: String, name: String, password: String): Result<User> {
        return try {
            Log.d(TAG, "Đang đăng ký với email: $email")
            
            val request = RegisterRequestDto(
                fullname = name,
                email = email,
                password = password
            )
            
            val response = ApiClient.authApi.register(request)
            
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    val userData = authResponse.data
                    val userDto = userData?.user
                    
                    if (userDto != null && userData.accessToken != null) {
                        val user = User(
                            id = userDto.id ?: "",
                            email = userDto.email ?: email,
                            name = userDto.fullname ?: userDto.name ?: name,
                            token = userData.accessToken,
                            isLoggedIn = true
                        )
                        userDao.insertUser(user)
                        Log.d(TAG, "Đăng ký thành công: ${user.email}")
                        Result.success(user)
                    } else {
                        Log.e(TAG, "Đăng ký thất bại: Response không hợp lệ")
                        Result.failure(Exception(authResponse.message ?: "Đăng ký thất bại"))
                    }
                } ?: Result.failure(Exception("Không có dữ liệu phản hồi"))
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Đăng ký thất bại: $errorBody")
                Result.failure(Exception("Đăng ký thất bại: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi đăng ký", e)
            Result.failure(Exception("Lỗi kết nối: ${e.message}"))
        }
    }

    override suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            Log.d(TAG, "Đang đăng nhập với email: $email")
            
            val request = LoginRequestDto(
                email = email,
                password = password
            )
            
            val response = ApiClient.authApi.login(request)
            
            if (response.isSuccessful) {
                response.body()?.let { authResponse ->
                    val userData = authResponse.data
                    val userDto = userData?.user
                    
                    if (userDto != null && userData.accessToken != null) {
                        val user = User(
                            id = userDto.id ?: "",
                            email = userDto.email ?: email,
                            name = userDto.fullname ?: userDto.name ?: "",
                            token = userData.accessToken,
                            isLoggedIn = true
                        )
                        userDao.insertUser(user)
                        Log.d(TAG, "Đăng nhập thành công: ${user.email}")
                        Result.success(user)
                    } else {
                        Log.e(TAG, "Đăng nhập thất bại: Response không hợp lệ")
                        Result.failure(Exception(authResponse.message ?: "Đăng nhập thất bại"))
                    }
                } ?: Result.failure(Exception("Không có dữ liệu phản hồi"))
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "Đăng nhập thất bại: $errorBody")
                Result.failure(Exception("Email hoặc mật khẩu không đúng"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi đăng nhập", e)
            Result.failure(Exception("Lỗi kết nối: ${e.message}"))
        }
    }

    override suspend fun logout() {
        try {
            userDao.getCurrentUser()?.let {
                userDao.insertUser(it.copy(isLoggedIn = false, token = null))
            }
            Log.d(TAG, "Đã đăng xuất")
        } catch (e: Exception) {
            Log.e(TAG, "Lỗi khi đăng xuất", e)
        }
    }

    override suspend fun getCurrentUser(): User? {
        return userDao.getCurrentUser()
    }
}